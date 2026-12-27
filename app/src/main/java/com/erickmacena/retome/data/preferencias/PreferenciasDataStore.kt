package com.erickmacena.retome.data.preferencias

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStorePreferencias: DataStore<Preferences> by preferencesDataStore(name = "retome_preferencias")
