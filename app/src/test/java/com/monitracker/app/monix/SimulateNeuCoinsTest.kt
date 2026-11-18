/** One-off simulation: parse a single message with full trace and print everything. */
package com.monitracker.app.monix

import org.junit.Test

class SimulateNeuCoinsTest {
    @Test
    fun simulate() {
        val sms = RawSMS(
            sender = "TX-TNUCRD-S",
            body = "Important update Rakshit, We have credited 42 NeuCoins based on your latest NeuCard statement. Check your dashboard for referral benefits https://m.tneu.in/TNUCRD/nSNIvoG Tata Neu",
            timestamp = 1_793_503_800L,
        )
        val result = MonixParser.parseSMSWithTrace(sms, LedgerContext())
        println("=== RESULT ===")
        println("transaction = ${result.transaction}")
        println("--- trace ---")
        result.trace.forEach { t ->
            println("stage=${t.stage} passed=${t.passed} detail=${t.detail} reason=${t.reason}")
        }
    }
}
