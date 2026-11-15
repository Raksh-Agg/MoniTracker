package com.monitracker.app.monix

/**
 * GENERATED FILE — do not edit by hand.
 * Expected outputs produced by the canonical TypeScript Monix engine
 * (~/Gen/Coding/Monix) over the 108-message sample corpus.
 */
data class CorpusExpected(
    val id: String?,
    val type: String?,
    val amount: Double?,
    val paymentMode: String?,
    val category: String?,
    val rawMerchant: String?,
    val merchantName: String?,
    val upiVpa: String?,
    val referenceId: String?,
    val accountType: String?,
    val accountMask: String?,
    val availableBalance: Double?,
    val senderUnknown: Boolean?,
    val isSelfTransfer: Boolean?,
    val isReversed: Boolean?,
    val institution: String?,
    val confidence: Double?,
)

data class CorpusEntry(
    val sender: String,
    val body: String,
    val timestamp: Long,
    val expected: CorpusExpected?,
)

object MonixCorpus {
    val entries: List<CorpusEntry> = listOf(
        // #01
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 25.00 on 29-Sep-26; Sachin credited. UPI:315809843464. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1790699520,
            expected =
        CorpusExpected("txn_d445cf98", "DEBIT", 25.0, "UPI", "Transfers", "Sachin", "Sachin", null, "315809843464", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #02
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 180.00 on 30-Sep-26; KARTIKEYA SHARM credited. UPI:110793922752. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1790739720,
            expected =
        CorpusExpected("txn_f0ab2ade", "DEBIT", 180.0, "UPI", "Transfers", "KARTIKEYA SHARM", "Kartikeya Sharm", null, "110793922752", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #03
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 521.00 on 30-Sep-26; AYUSH JAIN credited. UPI:315823674008. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1790739720,
            expected =
        CorpusExpected("txn_e53d00ec", "DEBIT", 521.0, "UPI", "Transfers", "AYUSH JAIN", "Ayush Jain", null, "315823674008", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #04
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 516.00 on 30-Sep-26; PRANJAL DWIVEDI credited. UPI:315823703496. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1790739720,
            expected =
        CorpusExpected("txn_742decb6", "DEBIT", 516.0, "UPI", "Transfers", "PRANJAL DWIVEDI", "Pranjal Dwivedi", null, "315823703496", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #05
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 15.00 on 30-Sep-26; HungerBox credited. UPI:627384929434. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1790773440,
            expected =
        CorpusExpected("txn_209ba469", "DEBIT", 15.0, "UPI", "Food & Dining", "HungerBox", "Hungerbox", null, "627384929434", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #06
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 169.00 on 02-Oct-26; TAJENDER SINGH credited. UPI:110813918871. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1790933640,
            expected =
        CorpusExpected("txn_3488f65d", "DEBIT", 169.0, "UPI", "Transfers", "TAJENDER SINGH", "Tajender Singh", null, "110813918871", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #07
        CorpusEntry("AD-ICICIT-S", "Rs 4000.00 debited from ICICI Bank Savings Account XX666 on 03-Oct-26 towards Indian Clearing for Nifty50 AutoPay Retrieval Ref No.627696362395", 1790993160,
            expected =
        CorpusExpected("txn_34e7ff7d", "DEBIT", 4000.0, "UNKNOWN", "Investments & EMI", "Indian Clearing for Nifty", "Indian Clearing For Nifty", null, "627696362395", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #08
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 13496.00 on 03-Oct-26; HDFC Bank Credi credited. UPI:217130627168. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1791005820,
            expected =
        CorpusExpected("txn_c15c870a", "DEBIT", 13496.0, "UPI", "Transfers", "HDFC Bank Credi", "Hdfc Bank Credi", null, "217130627168", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #09
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 3170.00 on 03-Oct-26; YSH CORNER BAR credited. UPI:316075156297. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1791032940,
            expected =
        CorpusExpected("txn_9e4a0bcf", "DEBIT", 3170.0, "UPI", "Transfers", "YSH CORNER BAR", "Ysh Corner Bar", null, "316075156297", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #10
        CorpusEntry("AD-ICICIT-S", "Dear Customer, Acct XX666 is credited with Rs 3170.00 on 03-Oct-26 from ALLRICH HAYDEN . UPI:627698470310-ICICI Bank.", 1791032940,
            expected =
        CorpusExpected("txn_93657248", "CREDIT", 3170.0, "UPI", "Transfers", "ALLRICH HAYDEN", "Allrich Hayden", null, "627698470310", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #11
        CorpusEntry("AD-ICICIT-S", "Rs 2000.00 debited from ICICI Bank Savings Account XX666 on 05-Oct-26 towards Indian Clearing for Nifty50 AutoPay Retrieval Ref No.664441722242", 1791165900,
            expected =
        CorpusExpected("txn_10844125", "DEBIT", 2000.0, "UNKNOWN", "Investments & EMI", "Indian Clearing for Nifty", "Indian Clearing For Nifty", null, "664441722242", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #12
        CorpusEntry("AD-ICICIT-S", "Rs 2000.00 debited from ICICI Bank Savings Account XX666 on 05-Oct-26 towards Indian Clearing for Nifty50 AutoPay Retrieval Ref No.664442041523", 1791165900,
            expected =
        CorpusExpected("txn_caaa94d2", "DEBIT", 2000.0, "UNKNOWN", "Investments & EMI", "Indian Clearing for Nifty", "Indian Clearing For Nifty", null, "664442041523", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #13
        CorpusEntry("AD-ICICIT-S", "Rs 2000.00 debited from ICICI Bank Savings Account XX666 on 05-Oct-26 towards Indian Clearing for Nifty50 AutoPay Retrieval Ref No.664443119568", 1791165900,
            expected =
        CorpusExpected("txn_0f612036", "DEBIT", 2000.0, "UNKNOWN", "Investments & EMI", "Indian Clearing for Nifty", "Indian Clearing For Nifty", null, "664443119568", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #14
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 883.00 on 05-Oct-26; ALLRICH HAYDEN credited. UPI:110845322233. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1791220860,
            expected =
        CorpusExpected("txn_a8ed49e3", "DEBIT", 883.0, "UPI", "Transfers", "ALLRICH HAYDEN", "Allrich Hayden", null, "110845322233", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #15
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XXX666 debited with INR 4000.00 on 07-Oct-26. Acct XXX354 credited.UPI:615525737848.Call 18002662 for dispute or SMS BLOCK 666 to 9215676766.", 1791357900,
            expected =
        CorpusExpected("txn_36191475", "DEBIT", 4000.0, "UPI", "Transfers", null, null, null, "615525737848", "BANK", "666", null, false, false, false, "ICICI Bank", 0.9)),
        // #16
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 150.00 on 09-Oct-26; KARTIKEYA SHARM credited. UPI:110873254378. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1791518100,
            expected =
        CorpusExpected("txn_50eb3f64", "DEBIT", 150.0, "UPI", "Transfers", "KARTIKEYA SHARM", "Kartikeya Sharm", null, "110873254378", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #17
        CorpusEntry("AD-ICICIT-S", "Dear Customer, Acct XX666 is credited with Rs 60.00 on 09-Oct-26 from ALLRICH HAYDEN . UPI:110873815658-ICICI Bank.", 1791523680,
            expected =
        CorpusExpected("txn_cc3e3a13", "CREDIT", 60.0, "UPI", "Transfers", "ALLRICH HAYDEN", "Allrich Hayden", null, "110873815658", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #18
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 128.57 on 14-Oct-26; KARTIKEYA SHARM credited. UPI:110913727883. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1791953580,
            expected =
        CorpusExpected("txn_839f7ac9", "DEBIT", 128.57, "UPI", "Transfers", "KARTIKEYA SHARM", "Kartikeya Sharm", null, "110913727883", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #19
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 125.00 on 15-Oct-26; TAJENDER SINGH credited. UPI:110922822193. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1792051500,
            expected =
        CorpusExpected("txn_cc36e5a1", "DEBIT", 125.0, "UPI", "Transfers", "TAJENDER SINGH", "Tajender Singh", null, "110922822193", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #20
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 83.33 on 18-Oct-26; TAJENDER SINGH credited. UPI:110945938887. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1792302660,
            expected =
        CorpusExpected("txn_ce93d464", "DEBIT", 83.33, "UPI", "Transfers", "TAJENDER SINGH", "Tajender Singh", null, "110945938887", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #21
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 55.00 on 18-Oct-26; Naveen Gogare credited. UPI:218402995722. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1792332420,
            expected =
        CorpusExpected("txn_56469aec", "DEBIT", 55.0, "UPI", "Transfers", "Naveen Gogare", "Naveen Gogare", null, "218402995722", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #22
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 65.00 on 18-Oct-26; DHILIPKUMAR S credited. UPI:218413530132. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1792338720,
            expected =
        CorpusExpected("txn_251ec42f", "DEBIT", 65.0, "UPI", "Transfers", "DHILIPKUMAR S", "Dhilipkumar S", null, "218413530132", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #23
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 150.00 on 21-Oct-26; KARTIKEYA SHARM credited. UPI:110968053557. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1792554480,
            expected =
        CorpusExpected("txn_c641581d", "DEBIT", 150.0, "UPI", "Transfers", "KARTIKEYA SHARM", "Kartikeya Sharm", null, "110968053557", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #24
        CorpusEntry("AD-ICICIT-S", "Dear Customer, Acct XX666 is credited with Rs 63.00 on 21-Oct-26 from TAJENDER SINGH. UPI:666002109415-ICICI Bank.", 1792572780,
            expected =
        CorpusExpected("txn_a80b3747", "CREDIT", 63.0, "UPI", "Transfers", "TAJENDER SINGH", "Tajender Singh", null, "666002109415", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #25
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 30.00 on 28-Oct-26; New Shanthi Pro credited. UPI:317862992664. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1793166780,
            expected =
        CorpusExpected("txn_85625d63", "DEBIT", 30.0, "UPI", "Transfers", "New Shanthi Pro", "New Shanthi Pro", null, "317862992664", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #26
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 14077.00 on 30-Oct-26; DOFF PUB credited. UPI:318059380060. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1793383440,
            expected =
        CorpusExpected("txn_2ac3cce4", "DEBIT", 14077.0, "UPI", "Food & Dining", "DOFF PUB", "Doff Pub", null, "318059380060", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #27
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 15750.00 on 01-Nov-26; POONGODI A credited. UPI:617277427873. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1793548620,
            expected =
        CorpusExpected("txn_ecf77e9f", "DEBIT", 15750.0, "UPI", "Transfers", "POONGODI A", "Poongodi A", null, "617277427873", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #28
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 2000.00 on 02-Nov-26; M Punniyamoorth credited. UPI:219573960936. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1793633580,
            expected =
        CorpusExpected("txn_c30d864f", "DEBIT", 2000.0, "UPI", "Transfers", "M Punniyamoorth", "M Punniyamoorth", null, "219573960936", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #29
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XXX666 debited with INR 6000.00 on 02-Nov-26. Acct XXX354 credited.UPI:617351705797.Call 18002662 for dispute or SMS BLOCK 666 to 9215676766.", 1793642640,
            expected =
        CorpusExpected("txn_7f433794", "DEBIT", 6000.0, "UPI", "Transfers", null, null, null, "617351705797", "BANK", "666", null, false, false, false, "ICICI Bank", 0.9)),
        // #30
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 125.00 on 03-Nov-26; RAMRAHEES credited. UPI:219628838311. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1793706000,
            expected =
        CorpusExpected("txn_63efcad8", "DEBIT", 125.0, "UPI", "Transfers", "RAMRAHEES", "Ramrahees", null, "219628838311", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #31
        CorpusEntry("AD-ICICIT-S", "Rs 2000.00 successfully debited from ICICI Bank XX666 on 05-Nov-26 towards Indian Clearing via UPI AutoPay mandate . RRN: 667576731058", 1793843520,
            expected =
        CorpusExpected("txn_76289013", "DEBIT", 2000.0, "UPI", "Investments & EMI", "Indian Clearing", "Indian Clearing", null, "667576731058", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #32
        CorpusEntry("AD-ICICIT-S", "Rs 2000.00 successfully debited from ICICI Bank XX666 on 05-Nov-26 towards Indian Clearing via UPI AutoPay mandate . RRN: 667577557403", 1793843520,
            expected =
        CorpusExpected("txn_090e90d6", "DEBIT", 2000.0, "UPI", "Investments & EMI", "Indian Clearing", "Indian Clearing", null, "667577557403", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #33
        CorpusEntry("AD-ICICIT-S", "ICICI Bank Acct XX666 debited for Rs 270.00 on 14-Nov-26; Vipin Kumar credited. UPI:618184675101. Call 18002662 for dispute. SMS BLOCK 666 to 9215676766.", 1794665400,
            expected =
        CorpusExpected("txn_b92af88a", "DEBIT", 270.0, "UPI", "Transfers", "Vipin Kumar", "Vipin Kumar", null, "618184675101", "BANK", "666", null, false, false, false, "ICICI Bank", 1.0)),
        // #34
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.263.00 On HDFC Bank Card 7966 At vyapar.172426931661@hdfcb by UPI 307537205984 On 06-06 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1780760220,
            expected =
        CorpusExpected("txn_c066d869", "DEBIT", 263.0, "UPI", "Transfers", "vyapar.172426931661@hdfcb", "Vyapar 172426931661", "vyapar.172426931661@hdfcb", "307537205984", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #35
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.210.00 On HDFC Bank Card 7966 At burgerkingindiapvtlt.4228 by UPI 208923829254 On 20-06 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1781963160,
            expected =
        CorpusExpected("txn_7003c2de", "DEBIT", 210.0, "UPI", "Food & Dining", "burgerkingindiapvtlt.4228", "Burgerkingindiapvtlt 4228", null, "208923829254", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #36
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.32.00 On HDFC Bank Card 7966 At paytmqr6ykkc3@ptys by UPI 609111640835 On 24-06 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1782270300,
            expected =
        CorpusExpected("txn_4d364614", "DEBIT", 32.0, "UPI", "Transfers", "paytmqr6ykkc3@ptys", "Ykkc3", "paytmqr6ykkc3@ptys", "609111640835", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #37
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.3600.00 On HDFC Bank Card 7966 At paytm-69994681@ptys by UPI 609333345705 On 27-06 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1782575280,
            expected =
        CorpusExpected("txn_766358e7", "DEBIT", 3600.0, "UPI", "Transfers", "paytm-69994681@ptys", "Paytm 69994681", "paytm-69994681@ptys", "609333345705", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #38
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.420.00 On HDFC Bank Card 7966 At q207124980@ybl by UPI 309355483477 On 28-06 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1782613320,
            expected =
        CorpusExpected("txn_be744f14", "DEBIT", 420.0, "UPI", "Transfers", "q207124980@ybl", "Q207124980", "q207124980@ybl", "309355483477", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #39
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.50.00 On HDFC Bank Card 7966 At paytmqr281005050101d4qbw0 by UPI 611898345368 On 09-08 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1786295100,
            expected =
        CorpusExpected("txn_7c0fcc04", "DEBIT", 50.0, "UPI", "Transfers", "paytmqr281005050101d4qbw0", "D4qbw0", null, "611898345368", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #40
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.50.00 On HDFC Bank Card 7966 At paytm.s1cxwm0@pty by UPI 212901762102 On 10-08 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1786376940,
            expected =
        CorpusExpected("txn_4dbdf299", "DEBIT", 50.0, "UPI", "Transfers", "paytm.s1cxwm0@pty", "Paytm S1cxwm0", "paytm.s1cxwm0@pty", "212901762102", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #41
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.180.00 On HDFC Bank Card 7966 At paytmqr60lz1l@ptys by UPI 313872843718 On 03-09 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1788448740,
            expected =
        CorpusExpected("txn_10109100", "DEBIT", 180.0, "UPI", "Transfers", "paytmqr60lz1l@ptys", "Lz1l", "paytmqr60lz1l@ptys", "313872843718", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #42
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.25.00 On HDFC Bank Card 7966 At paytmqr6pdo8m@ptys by UPI 314417053309 On 11-09 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1789101540,
            expected =
        CorpusExpected("txn_1ae0ddd2", "DEBIT", 25.0, "UPI", "Transfers", "paytmqr6pdo8m@ptys", "Pdo8m", "paytmqr6pdo8m@ptys", "314417053309", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #43
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.150.00 On HDFC Bank Card 7966 At ibkpos.ep069336@icici by UPI 314463782036 On 11-09 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1789136640,
            expected =
        CorpusExpected("txn_751bc7e8", "DEBIT", 150.0, "UPI", "Transfers", "ibkpos.ep069336@icici", "Ibkpos Ep069336", "ibkpos.ep069336@icici", "314463782036", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #44
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.235.00 On HDFC Bank Card 7966 At rohilyafoodspvtltd.640486 by UPI 216580713661 On 26-09 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1790405160,
            expected =
        CorpusExpected("txn_dd8ea869", "DEBIT", 235.0, "UPI", "Transfers", "rohilyafoodspvtltd.640486", "Rohilyafoodspvtltd 640486", null, "216580713661", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #45
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.309.00 On HDFC Bank Card 7966 At q273599763@ybl by UPI 315548992683 On 26-09 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1790409180,
            expected =
        CorpusExpected("txn_aafbf7a6", "DEBIT", 309.0, "UPI", "Transfers", "q273599763@ybl", "Q273599763", "q273599763@ybl", "315548992683", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #46
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.120.00 On HDFC Bank Card 7966 At paytm-8774066@ptybl by UPI 216891540875 On 30-09 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1790751300,
            expected =
        CorpusExpected("txn_bb1c00a5", "DEBIT", 120.0, "UPI", "Transfers", "paytm-8774066@ptybl", "Paytm 8774066", "paytm-8774066@ptybl", "216891540875", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #47
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.415.83 On HDFC Bank Card 7966 At *4668@pty by UPI 617142921762 On 31-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1793414340,
            expected =
        CorpusExpected("txn_65818cef", "DEBIT", 415.83, "UPI", "Transfers", "*4668@pty", "4668", "*4668@pty", "617142921762", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #48
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.59.16 On HDFC Bank Card 7966 At NA by UPI 617185217413 On 31-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1793451900,
            expected =
        CorpusExpected("txn_f5ff31b2", "DEBIT", 59.16, "UPI", "Transfers", null, null, null, "617185217413", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 0.9)),
        // #49
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.30.00 On HDFC Bank Card 7966 At *u0no@ptys by UPI 318117387905 On 31-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1793455860,
            expected =
        CorpusExpected("txn_08185211", "DEBIT", 30.0, "UPI", "Transfers", "*u0no@ptys", "U0no", "*u0no@ptys", "318117387905", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #50
        CorpusEntry("JX-HDFCBK-S", "Login Alert! We noticed that there was a login to your NetBanking. If it wasn''t you, please call us immediately at 18002586161. Stay secure with HDFC Bank!", 1793605020,
            expected =
        null),
        // #51
        CorpusEntry("JX-HDFCBK-S", "Amt Deducted! Rs.1,25,943.00 from your HDFC Bank A/c XX8542 for NEFT transaction via HDFC Bank Online Banking Not you?Call 18002586161/SMS BLOCK OB to 7308080808", 1793605020,
            expected =
        CorpusExpected("txn_ada74fc5", "DEBIT", 125943.0, "NEFT", "Uncategorized", null, null, null, null, "BANK", "8542", null, false, false, false, "HDFC Bank", 0.8)),
        // #52
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.125.00 On HDFC Bank Card 7966 At *6432@ybl by UPI 219628372426 On 03-11 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1793705700,
            expected =
        CorpusExpected("txn_5eeb4082", "DEBIT", 125.0, "UPI", "Transfers", "*6432@ybl", "6432", "*6432@ybl", "219628372426", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #53
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.360.00 On HDFC Bank Card 7966 At *qpv1@pty by UPI 318661407801 On 07-11 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1794056100,
            expected =
        CorpusExpected("txn_ef89fa9d", "DEBIT", 360.0, "UPI", "Transfers", "*qpv1@pty", "Qpv1", "*qpv1@pty", "318661407801", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #54
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.50.00 On HDFC Bank Card 7966 At *mnhd@ptys by UPI 220159838614 On 09-11 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1794236880,
            expected =
        CorpusExpected("txn_81a4acf8", "DEBIT", 50.0, "UPI", "Transfers", "*mnhd@ptys", "Mnhd", "*mnhd@ptys", "220159838614", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #55
        CorpusEntry("JX-HDFCBK-S", "Txn Rs.783.84 On HDFC Bank Card 7966 At *show@axb by UPI 220460579035 On 13-11 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1794582480,
            expected =
        CorpusExpected("txn_44e8962d", "DEBIT", 783.84, "UPI", "Transfers", "*show@axb", "Show", "*show@axb", "220460579035", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #56
        CorpusEntry("JX-HDFCBK-S", "Spent Rs.444.35 On HDFC Bank Card 7966 At ZOMATO new On 2026-01-18:11:54:34.Not You? To Block +Reissue Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1794585480,
            expected =
        CorpusExpected("txn_68f7c6ec", "DEBIT", 444.35, "CARD", "Food & Dining", "ZOMATO new", "Zomato New", null, null, "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 0.9)),
        // #57
        CorpusEntry("JK-NSESMS-S", "ZERODHABROKINGLIMITED on 18-04-2026 reported your Fund bal Rs.0.000 & Securities bal 0.000. This excludes your Bank, DP & PMS bal with the broker-NSE", 1776998460,
            expected =
        null),
        // #58
        CorpusEntry("JK-NSESMS-S", "ZERODHABROKINGLIMITED on 05-09-2026 reported your Fund bal Rs.0.000 & Securities bal 0.000. This excludes your Bank, DP & PMS bal with the broker-NSE", 1789085640,
            expected =
        null),
        // #59
        CorpusEntry("JK-NSESMS-S", "ZERODHABROKINGLIMITED on 07-11-2026 reported your Fund bal Rs.0.000 & Securities bal 0.000. This excludes your Bank, DP & PMS bal with the broker-NSE", 1794010800,
            expected =
        null),
        // #60
        CorpusEntry("VD-HDFCBK-S", "Txn Rs.970.00 On HDFC Bank Card 7966 At landmarkspar@ybl by UPI 306324626990 On 17-05 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1779022260,
            expected =
        CorpusExpected("txn_e5a43800", "DEBIT", 970.0, "UPI", "Shopping", "landmarkspar@ybl", "Landmarkspar", "landmarkspar@ybl", "306324626990", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #61
        CorpusEntry("VD-HDFCBK-S", "Txn Rs.1044.00 On HDFC Bank Card 7966 At chulhachaukidadhaba.68077 by UPI 607545253695 On 07-06 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1780823520,
            expected =
        CorpusExpected("txn_32c6dc26", "DEBIT", 1044.0, "UPI", "Food & Dining", "chulhachaukidadhaba.68077", "Chulhachaukidadhaba 68077", null, "607545253695", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #62
        CorpusEntry("VD-HDFCBK-S", "Txn Rs.25.00 On HDFC Bank Card 7966 At gurukripa777@aubank by UPI 307657871189 On 08-06 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1780930200,
            expected =
        CorpusExpected("txn_22bfe9bc", "DEBIT", 25.0, "UPI", "Transfers", "gurukripa777@aubank", "Gurukripa777", "gurukripa777@aubank", "307657871189", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #63
        CorpusEntry("VD-HDFCBK-S", "Update! INR 1,18,812.00 deposited in HDFC Bank A/c XX8542 on 29-JUN-26 for NEFT Cr-CITI0000004-TEXAS INSTRUMENTS(I)PVT LTD-RAKSHIT AGGARWAL-CITIN26689138825.Avl bal INR 6,21,422.00. Cheque deposits in A/C are subject to clearing", 1782715080,
            expected =
        CorpusExpected("txn_646d1643", "CREDIT", 118812.0, "NEFT", "Transfers", "clearing", "Clearing", null, null, "BANK", "8542", 621422.0, false, false, false, "HDFC Bank", 0.9)),
        // #64
        CorpusEntry("VD-HDFCBK-S", "Txn Rs.1000.00 On HDFC Bank Card 7966 At 11901111@cbin by UPI 210907780317 On 16-07 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1784180220,
            expected =
        CorpusExpected("txn_eb5012b0", "DEBIT", 1000.0, "UPI", "Transfers", "11901111@cbin", "11901111", "11901111@cbin", "210907780317", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #65
        CorpusEntry("VD-HDFCBK-S", "Alert! Rs. 119 refunded by UPICC-310590155973-17-07-2026 on 22/JUL/2026 & adjusted against HDFC Bank Credit Card 7966 View updated balance here: https://1.hdfc.bank.in/HDFCBK/s/1dlYMX54", 1784806620,
            expected =
        CorpusExpected("txn_4f0bf8b7", "REFUND", 119.0, "CARD", "Uncategorized", null, null, null, null, "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 0.8)),
        // #66
        CorpusEntry("VD-HDFCBK-S", "Update! INR 1,18,070.00 deposited in HDFC Bank A/c XX8542 on 28-SEP-26 for NEFT Cr-CITI0000004-TEXAS INSTRUMENTS(I)PVT LTD-RAKSHIT AGGARWAL-CITIN26735336665.Avl bal INR 6,23,838.00. Cheque deposits in A/C are subject to clearing", 1790588580,
            expected =
        CorpusExpected("txn_fa6237b4", "CREDIT", 118070.0, "NEFT", "Transfers", "clearing", "Clearing", null, null, "BANK", "8542", 623838.0, false, false, false, "HDFC Bank", 0.9)),
        // #67
        CorpusEntry("VD-HDFCBK-S", "Txn Rs.55.00 On HDFC Bank Card 7966 At q622101568@ybl by UPI 615703231927 On 09-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1791558480,
            expected =
        CorpusExpected("txn_49b43091", "DEBIT", 55.0, "UPI", "Transfers", "q622101568@ybl", "Q622101568", "q622101568@ybl", "615703231927", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #68
        CorpusEntry("VD-HDFCBK-S", "Update! INR 1,25,943.00 deposited in HDFC Bank A/c XX8542 on 29-OCT-26 for NEFT Cr-CITI0000004-TEXAS INSTRUMENTS(I)PVT LTD-RAKSHIT AGGARWAL-CITIN26751219787.Avl bal INR 7,53,028.00. Cheque deposits in A/C are subject to clearing", 1793248500,
            expected =
        CorpusExpected("txn_3271c094", "CREDIT", 125943.0, "NEFT", "Transfers", "clearing", "Clearing", null, null, "BANK", "8542", 753028.0, false, false, false, "HDFC Bank", 0.9)),
        // #69
        CorpusEntry("VD-HDFCBK-S", "DEAR HDFCBANK CARDMEMBER, PAYMENT OF Rs. 15656.00 RECEIVED TOWARDS YOUR CREDIT CARD ENDING WITH 7966 ON 3-11-2026.YOUR AVAILABLE LIMIT IS RS. 300000.00", 1793700960,
            expected =
        CorpusExpected("txn_840258b5", "CREDIT", 15656.0, "CARD", "Uncategorized", null, null, null, null, "CREDIT_CARD", "7966", 300000.0, false, false, false, "HDFC Bank", 0.8)),
        // #70
        CorpusEntry("VD-HDFCBK-S", "Txn Rs.55.00 On HDFC Bank Card 7966 At *mnhd@ptys by UPI 220161937148 On 09-11 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1794238500,
            expected =
        CorpusExpected("txn_c21a274f", "DEBIT", 55.0, "UPI", "Transfers", "*mnhd@ptys", "Mnhd", "*mnhd@ptys", "220161937148", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #71
        CorpusEntry("TX-TNUCRD-S", "Important update Rakshit, We have credited 42 NeuCoins based on your latest NeuCard statement. Check your dashboard for referral benefits https://m.tneu.in/TNUCRD/nSNIvoG Tata Neu", 1793503800,
            expected =
        null),
        // #72
        CorpusEntry("AD-EDLAMC-S", "Hello, your purchase request dated 05/08/2026 under Edelweiss Flexi Cap Fund - Direct Plan Growth for Rs.2,000.00 has been processed @ NAV of Rs.46.656 and 42.865 units are allotted in Folio: XXXXXXXXX205 -Edelweiss Asset Management Limited", 1785978360,
            expected =
        CorpusExpected("txn_e60e2bd9", "DEBIT", 2000.0, "UNKNOWN", "Uncategorized", null, null, null, null, null, null, null, true, false, false, null, 0.7)),
        // #73
        CorpusEntry("AD-EDLAMC-S", "Hello, your purchase request dated 05/10/2026 under Edelweiss Flexi Cap Fund - Direct Plan Growth for Rs.2,000.00 has been processed @ NAV of Rs.43.363 and 46.120 units are allotted in Folio: XXXXXXXXX205 -Edelweiss Asset Management Limited", 1791249960,
            expected =
        CorpusExpected("txn_bddc4718", "DEBIT", 2000.0, "UNKNOWN", "Uncategorized", null, null, null, null, null, null, null, true, false, false, null, 0.7)),
        // #74
        CorpusEntry("AD-EDLAMC-S", "Hello, your purchase request dated 05/11/2026 under Edelweiss Flexi Cap Fund - Direct Plan Growth for Rs.2,000.00 has been processed @ NAV of Rs.45.934 and 43.539 units are allotted in Folio: XXXXXXXXX205 -Edelweiss Asset Management Limited", 1793925900,
            expected =
        CorpusExpected("txn_3210ddd3", "DEBIT", 2000.0, "UNKNOWN", "Uncategorized", null, null, null, null, null, null, null, true, false, false, null, 0.7)),
        // #75
        CorpusEntry("AD-AIRDOT-S", "Alert: On receiving any unwanted SMS , please complain by calling 1909 or send SMS to 1909 in format 'SMS Content, Sender No, dd/mm/yy' or visit bit.ly/2qBK0vp to report through Airtel Thanks App.", 1789574100,
            expected =
        null),
        // #76
        CorpusEntry("AD-AIRDOT-S", "Report complaints related to cyber crime at National Cyber Crime Reporting Portal (https://cybercrime.gov.in) of MHA.", 1790957820,
            expected =
        null),
        // #77
        CorpusEntry("AD-AIRDOT-S", "While receiving an international call, if an Indian number or no number is displayed on your phone, please inform on the DoT tollfree number 1800110420/1963.", 1793722800,
            expected =
        null),
        // #78
        CorpusEntry("AX-ICICIT-T", "ICICI Bank SAVINGS Account XX666 will be debited for Rs 2000.00 on 05-Sep-26 towards Autopay for Indian Clearing, Nifty50, Unique Mandate Number 39786a0b38947936e0630d27b10a756b@ptsbi", 1788482400,
            expected =
        null),
        // #79
        CorpusEntry("AX-ICICIT-T", "ICICI Bank SAVINGS Account XX666 will be debited for Rs 2000.00 on 05-Oct-26 towards Autopay for Indian Clearing, Nifty50, Unique Mandate Number 39786a0b38947936e0630d27b10a756b@ptsbi", 1791075420,
            expected =
        null),
        // #80
        CorpusEntry("AX-ICICIT-T", "ICICI Bank SAVINGS Account XX666 will be debited for Rs 4000.00 on 03-Nov-26 towards Autopay for Indian Clearing, Nifty50, Unique Mandate Number 39786a0b38947936e0630d27b10a756b@ptsbi", 1793580000,
            expected =
        null),
        // #81
        CorpusEntry("AX-ICICIT-T", "ICICI Bank SAVINGS Account XX666 will be debited for Rs 2000.00 on 05-Nov-26 towards Autopay for Indian Clearing, Nifty50, Unique Mandate Number 39786a0b38947936e0630d27b10a756b@ptsbi", 1793752560,
            expected =
        null),
        // #82
        CorpusEntry("AX-ICICIT-T", "ICICI Bank SAVINGS Account XX666 will be debited for Rs 2000.00 on 05-Nov-26 towards Autopay for Indian Clearing, Nifty50, Unique Mandate Number 39786a0b38947936e0630d27b10a756b@ptsbi", 1793752560,
            expected =
        null),
        // #83
        CorpusEntry("BP-ICICIT-S", "ICICI Bank Account XX666 credited:Rs. 1,25,943.00 on 02-Nov-26. Info NEFT-HDFCH01371339765-RAKSHI. Available Balance is Rs. 1,58,345.45.", 1793606760,
            expected =
        CorpusExpected("txn_aad7df47", "CREDIT", 125943.0, "NEFT", "Uncategorized", null, null, null, null, "BANK", "666", 158345.45, false, false, false, "ICICI Bank", 0.8)),
        // #84
        CorpusEntry("BP-ICICIT-S", "ICICI Bank Acc XX666 debited Rs. 45,000.00 on 03-Nov-26 InfoBIL*INFT*FK36.Avl Bal Rs. 1,05,345.45.To dispute call 18002662 or SMS BLOCK 666 to 9215676766", 1793667600,
            expected =
        CorpusExpected("txn_cacc7641", "DEBIT", 45000.0, "UNKNOWN", "Uncategorized", null, null, null, null, "BANK", "666", 105345.45, false, false, false, "ICICI Bank", 0.8)),
        // #85
        CorpusEntry("AX-Pluxee-S", "Your Pluxee Card has been successfully credited with Rs.12000 towards Meal Wallet on Fri Oct 30 2026 19:34:01. Your current Meal Wallet balance is Rs.22336.86.", 1793369460,
            expected =
        CorpusExpected("txn_fff010dd", "CREDIT", 12000.0, "CARD", "Uncategorized", "Meal Wallet", "Meal Wallet", null, null, "WALLET", "", 22336.86, false, false, false, "Pluxee", 0.9)),
        // #86
        CorpusEntry("AX-Pluxee-S", "Rs. 4.00 deducted from your Pluxee Card xxxx4502 towards ONLINE CONVENIENCE FEE. Pluxee", 1793550060,
            expected =
        CorpusExpected("txn_83724cb5", "DEBIT", 4.0, "CARD", "Uncategorized", "ONLINE CONVENIENCE FEE", "Online Convenience Fee", null, null, "WALLET", "4502", null, false, false, false, "Pluxee", 0.9)),
        // #87
        CorpusEntry("VM-LULUHP-S", "Dear Rakshith, Thank you for shopping with Lulu Hypermarket, Please view your purchase details here https://knvl.me/LULUHP/l2Y1FIJ.", 1793464440,
            expected =
        null),
        // #88
        CorpusEntry("JM-Pluxee-S", "Rs. 5187.00 spent from Pluxee Meal wallet, card no.xx4502 on 5-10-2026 15:14:31 at GOEL STORES GHAZIABAD. Avl bal Rs.17107.54. Not you call 18002106919", 1791193440,
            expected =
        CorpusExpected("txn_2d30e4e4", "DEBIT", 5187.0, "CARD", "Shopping", "GOEL STORES GHAZIABAD", "Goel Stores Ghaziabad", null, null, "WALLET", "4502", 17107.54, false, false, false, "Pluxee", 0.9)),
        // #89
        CorpusEntry("JM-Pluxee-S", "Rs. 2.00 deducted from your Pluxee Card xxxx4502 towards ONLINE CONVENIENCE FEE. Pluxee", 1791218820,
            expected =
        CorpusExpected("txn_70758a98", "DEBIT", 2.0, "CARD", "Uncategorized", "ONLINE CONVENIENCE FEE", "Online Convenience Fee", null, null, "WALLET", "4502", null, false, false, false, "Pluxee", 0.9)),
        // #90
        CorpusEntry("JM-Pluxee-S", "Rs. 231.00 spent from Pluxee Meal wallet, card no.xx4502 on 27-10-2026 22:38:42 at ZEPTO . Avl bal Rs.10567.86. Not you call 18002106919", 1793120880,
            expected =
        CorpusExpected("txn_4704e959", "DEBIT", 231.0, "CARD", "Groceries", "ZEPTO", "Zepto", null, null, "WALLET", "4502", 10567.86, false, false, false, "Pluxee", 0.9)),
        // #91
        CorpusEntry("JM-Pluxee-S", "Rs. 2.00 deducted from your Pluxee Card xxxx4502 towards ONLINE CONVENIENCE FEE. Pluxee", 1793195580,
            expected =
        CorpusExpected("txn_eab7981f", "DEBIT", 2.0, "CARD", "Uncategorized", "ONLINE CONVENIENCE FEE", "Online Convenience Fee", null, null, "WALLET", "4502", null, false, false, false, "Pluxee", 0.9)),
        // #92
        CorpusEntry("JM-Pluxee-S", "Rs. 20637.00 spent from Pluxee Meal wallet, card no. on 2-11-2026 17:47:38 at GOEL STORES GHAZIABAD. Avl bal Rs.674.64. Not you call 18002106919", 1793621820,
            expected =
        CorpusExpected("txn_8850ebd1", "DEBIT", 20637.0, "CARD", "Shopping", "GOEL STORES GHAZIABAD", "Goel Stores Ghaziabad", null, null, "WALLET", "", 674.64, false, false, false, "Pluxee", 0.9)),
        // #93
        CorpusEntry("BP-Pluxee-S", "Rs. 326.39 spent from Pluxee Meal wallet, card no.xx4502 on 14-09-2026 16:47:38 at ETERNAL LIM. Avl bal Rs.24674.64. Not you call 18002106919", 1793624820,
            expected =
        CorpusExpected("txn_35041c17", "DEBIT", 326.39, "CARD", "Uncategorized", "ETERNAL LIM", "Eternal Lim", null, null, "WALLET", "4502", 24674.64, false, false, false, "Pluxee", 0.9)),
        // #94
        CorpusEntry("BP-Pluxee-S", "Your Pluxee Card xx4502 has been credited with INR 326.39 on Mon Sep 14 2026 17:14:26as a reversal against a previous transaction on Sep 14,2026 16:46:38", 1793624820,
            expected =
        CorpusExpected("txn_0b497513", "REFUND", 326.39, "CARD", "Uncategorized", null, null, null, null, "WALLET", "4502", null, false, false, false, "Pluxee", 0.8)),
        // #95
        CorpusEntry("JD-RBISAY-S", "Be safe from fake loan waiver offers received from individuals/private entities. Deal only with your bank/NBFC. Report suspicious offers at sachet.rbi.org.in.", 1793430420,
            expected =
        null),
        // #96
        CorpusEntry("VM-HDFCBK-S", "Txn Rs.350.00 On HDFC Bank Card 7966 At *70-1@okbizaxis by UPI 218169391029 On 15-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1792080120,
            expected =
        CorpusExpected("txn_dfd8283a", "DEBIT", 350.0, "UPI", "Transfers", "*70-1@okbizaxis", "70 1", "*70-1@okbizaxis", "218169391029", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #97
        CorpusEntry("VM-HDFCBK-S", "Txn Rs.120.00 On HDFC Bank Card 7966 At *lsk0@pty by UPI 616216576573 On 17-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1792217460,
            expected =
        CorpusExpected("txn_be2c4d48", "DEBIT", 120.0, "UPI", "Transfers", "*lsk0@pty", "Lsk0", "*lsk0@pty", "616216576573", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #98
        CorpusEntry("VM-HDFCBK-S", "Txn Rs.305.00 On HDFC Bank Card 7966 At *9336@icici by UPI 616387166896 On 19-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1792414440,
            expected =
        CorpusExpected("txn_5f9a9cdb", "DEBIT", 305.0, "UPI", "Transfers", "*9336@icici", "9336", "*9336@icici", "616387166896", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #99
        CorpusEntry("VM-HDFCBK-S", "Txn Rs.40.00 On HDFC Bank Card 7966 At *vxrc@ptys by UPI 218542153355 On 20-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1792494720,
            expected =
        CorpusExpected("txn_41ea14be", "DEBIT", 40.0, "UPI", "Transfers", "*vxrc@ptys", "Vxrc", "*vxrc@ptys", "218542153355", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #100
        CorpusEntry("VM-HDFCBK-S", "Txn Rs.60.00 On HDFC Bank Card 7966 At *9336@icici by UPI 616468200462 On 20-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1792508280,
            expected =
        CorpusExpected("txn_229edb55", "DEBIT", 60.0, "UPI", "Transfers", "*9336@icici", "9336", "*9336@icici", "616468200462", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #101
        CorpusEntry("VM-HDFCBK-S", "Txn Rs.15.00 On HDFC Bank Card 7966 At *9336@icici by UPI 218635327569 On 21-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1792591020,
            expected =
        CorpusExpected("txn_f9a4e1fa", "DEBIT", 15.0, "UPI", "Transfers", "*9336@icici", "9336", "*9336@icici", "218635327569", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #102
        CorpusEntry("VM-HDFCBK-S", "Txn Rs.70.00 On HDFC Bank Card 7966 At *4erx@ptys by UPI 219019677622 On 26-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1793024040,
            expected =
        CorpusExpected("txn_8c5fb65e", "DEBIT", 70.0, "UPI", "Transfers", "*4erx@ptys", "4erx", "*4erx@ptys", "219019677622", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #103
        CorpusEntry("VM-HDFCBK-S", "Txn Rs.70.00 On HDFC Bank Card 7966 At *4527@ybl by UPI 317844082549 On 27-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1793119320,
            expected =
        CorpusExpected("txn_dec166a0", "DEBIT", 70.0, "UPI", "Transfers", "*4527@ybl", "4527", "*4527@ybl", "317844082549", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #104
        CorpusEntry("VM-HDFCBK-S", "Txn Rs.15.00 On HDFC Bank Card 7966 At *9336@icici by UPI 317986177270 On 29-10 Not You? Call 18002586161/SMS BLOCK CC 7966 to 7308080808", 1793290560,
            expected =
        CorpusExpected("txn_75464fbd", "DEBIT", 15.0, "UPI", "Transfers", "*9336@icici", "9336", "*9336@icici", "317986177270", "CREDIT_CARD", "7966", null, false, false, false, "HDFC Bank", 1.0)),
        // #105
        CorpusEntry("VM-ITDCPC-G", "Total TDS by Employer of PAN ETBXXXXX1H for Qtr ending Jun 30 is Rs 48,785 and cumulative TDS for TY 26-27 is Rs 48,785. View Form 26AS/ATS for details. ITD Team.", 1788954060,
            expected =
        null),
        // #106
        CorpusEntry("VM-ITDCPC-G", "Total corrected TDS by Employer of PAN ETBXXXXX1H for Qtr ending Mar 31 is Rs 65,397 and cumulative TDS for FY 25-26 is Rs 1,83,561. View 26AS/ATS for details. ITD Team", 1788996720,
            expected =
        null),
        // #107
        CorpusEntry("VM-ITDCPC-G", "Total TDS by Employer of PAN ETBXXXXX1H for Qtr ending Sep 30 is Rs 97,117 and cumulative TDS for TY 26-27 is Rs 97,117. View Form 26AS/ATS for details. ITD Team.", 1793058960,
            expected =
        null),
        // #108
        CorpusEntry("AD-MYNTRA-S", "[#] 3671 is your OTP to login to Myntra. DO NOT share with anyone. MYNTRA never calls to ask for OTP. The otp expires in 10 mins. 0pSLY7DMr7s - Myntra", 1785216540,
            expected =
        null),
        // #109
        CorpusEntry("AD-MYNTRA-S", "Your Myntra account does not have an email or alternate mobile number. Please add one to secure your account.", 1785216540,
            expected =
        null),
        // #110
        CorpusEntry("AD-MYNTRA-S", "Thanks for registering with Myntra! Your account for 8800896019 is ready. Please log in to continue.", 1785216540,
            expected =
        null),
        // #111
        CorpusEntry("AD-MYNTRA-S", "[#] 1389 is your OTP to login to Myntra. DO NOT share with anyone. MYNTRA never calls to ask for OTP. The otp expires in 10 mins. 0pSLY7DMr7s - Myntra", 1792924740,
            expected =
        null),
        // #112
        CorpusEntry("AD-ZOMATO-S", "Refund of Rs. 326.39 for your Zomato order from Californi a Burrito has been initiated and will be credited by Sep 17, 2026 -ZOMATO", 1792924740,
            expected =
        null),
        // #113
        CorpusEntry("AD-ZOMATO-S", "Zomato Dining: Slot booked for 08:30PM, 27 Sep, for 3 people. Check out booking details: zoma.to/ZOMATO/zm/do/95622905396 -ZOMATO", 1792924740,
            expected =
        null),
        // #114
        CorpusEntry("CP-ZOMATO-S", "Refund of Rs. 326.39 for your Zomato order from Cailforni a Burrito has been successfulyy process and shall reflect in your account by now -ZOMATO", 1792924740,
            expected =
        null),
    )
}
