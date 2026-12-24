package com.erickmacena.retome

import org.junit.Assert.assertEquals
import org.junit.Test

class AppSmokeTest {
    @Test
    fun applicationIdCorrespondeAoPacote() {
        assertEquals("com.erickmacena.retome", BuildConfig.APPLICATION_ID)
    }
}
