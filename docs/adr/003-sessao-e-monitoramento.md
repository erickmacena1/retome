# 003 — Sessão em primeiro plano e monitoramento por UsageStatsManager

- **Data:** 2026-12-22
- **Status:** Vigente

## Contexto

A sessão precisa de notificação persistente atualizada a cada minuto, checkpoint interno por minuto, avisos periódicos, detecção de saída do app-alvo (tela inicial, outro app ou bloqueio de tela), encerramento automático e recuperação após desligamento/processo encerrado. A permissão deve ser minimamente invasiva (sem serviço de acessibilidade).

## Decisão

- Serviço em primeiro plano com corrotinas, iniciado antes de abrir o app-alvo e finalizado ao encerrar a sessão.
- Monitoramento do pacote em primeiro plano com `UsageStatsManager` (`UsageEvents`) e verificação da permissão com `AppOpsManager`; tela desligada observada por evento do sistema.
- Notificações em canais separados: persistente silenciosa de baixa importância; eventos com som padrão e vibração leve na notificação inicial.
- Checkpoint JSON por sessão gravado atomicamente a cada minuto completo na mesma rotina de atualização da notificação persistente (ver ADR 002); recuperação usa o último checkpoint como fim, registrando múltiplos de 60 s ou descartando abaixo de 1 minuto.
- Erros de gravação viram arquivos independentes de sessão pendente, sem bloquear novas sessões nem exibir popups.

## Alternativas avaliadas

- **AccessibilityService:** detecta primeiro plano com precisão, mas exige permissão de acessibilidade mais invasiva e é proibida pela RNF-06. Rejeitado.
- **WorkManager/AlarmManager sem serviço em primeiro plano:** não garante o serviço contínuo nem a notificação persistente minuto a minuto sob Doze e restrições de bateria. Rejeitado.
- **Apenas abrir o app-alvo e encerrar ao voltar manualmente:** não atende ao encerramento automático nem ao registro de tempo real. Rejeitado.
- **Sem checkpoint:** perderia o tempo lido em desligamentos/processos encerrados. Rejeitado.

## Consequências

- O app exige Acesso ao uso e notificações; o serviço em primeiro plano sempre precisa de notificação persistente (mesmo sem permissão de notificações visível, continua obrigatório).
- Polling de `UsageEvents` e otimizações de bateria do Samsung exigem validação no aparelho real.
- O serviço pode ser recriado pelo sistema e usa o checkpoint da sessão ativa para recuperação coerente; um arquivo de sessão corrompido não afeta os demais; mudanças manuais de relógio afetam a ordem dos timestamps e ficam como risco conhecido.
