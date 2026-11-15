/**
 * Verbatim port of src/data/banks.json — DLT/TRAI 6-char entity suffix registry.
 * Keys are the entity codes that follow the operator prefix (e.g. AD-HDFCBK -> HDFCBK).
 * Unknown transactional suffixes are still parsed with institution=null.
 */
package com.monitracker.app.monix

object MonixBanks {
    val suffixes: Map<String, InstitutionEntry> = mapOf(
        "HDFCBK" to InstitutionEntry("HDFC Bank", InstitutionKind.BANK),
        "HDFCBN" to InstitutionEntry("HDFC Bank", InstitutionKind.BANK),
        "ICICIB" to InstitutionEntry("ICICI Bank", InstitutionKind.BANK),
        "ICICBN" to InstitutionEntry("ICICI Bank", InstitutionKind.BANK),
        "ICICIT" to InstitutionEntry("ICICI Bank", InstitutionKind.BANK),
        "SBIUPI" to InstitutionEntry("State Bank of India", InstitutionKind.BANK),
        "SBIIN" to InstitutionEntry("State Bank of India", InstitutionKind.BANK),
        "SBIBNK" to InstitutionEntry("State Bank of India", InstitutionKind.BANK),
        "SBICRD" to InstitutionEntry("SBI Card", InstitutionKind.CARD),
        "AXISBN" to InstitutionEntry("Axis Bank", InstitutionKind.BANK),
        "AXISGB" to InstitutionEntry("Axis Bank", InstitutionKind.BANK),
        "AXISBK" to InstitutionEntry("Axis Bank", InstitutionKind.BANK),
        "AMEXIN" to InstitutionEntry("American Express", InstitutionKind.CARD),
        "KOTAKB" to InstitutionEntry("Kotak Mahindra Bank", InstitutionKind.BANK),
        "KTKBNK" to InstitutionEntry("Kotak Mahindra Bank", InstitutionKind.BANK),
        "INDUSB" to InstitutionEntry("IndusInd Bank", InstitutionKind.BANK),
        "IDFCBK" to InstitutionEntry("IDFC First Bank", InstitutionKind.BANK),
        "IDFBIN" to InstitutionEntry("IDFC First Bank", InstitutionKind.BANK),
        "YESBNK" to InstitutionEntry("Yes Bank", InstitutionKind.BANK),
        "PNBANK" to InstitutionEntry("Punjab National Bank", InstitutionKind.BANK),
        "PNBWIN" to InstitutionEntry("Punjab National Bank", InstitutionKind.BANK),
        "CNRBIN" to InstitutionEntry("Canara Bank", InstitutionKind.BANK),
        "CANBNK" to InstitutionEntry("Canara Bank", InstitutionKind.BANK),
        "UNIONB" to InstitutionEntry("Union Bank of India", InstitutionKind.BANK),
        "UBININ" to InstitutionEntry("Union Bank of India", InstitutionKind.BANK),
        "BOBADS" to InstitutionEntry("Bank of Baroda", InstitutionKind.BANK),
        "BARBNK" to InstitutionEntry("Bank of Baroda", InstitutionKind.BANK),
        "MSGBNK" to InstitutionEntry("Bank of Maharashtra", InstitutionKind.BANK),
        "IOBANK" to InstitutionEntry("Indian Overseas Bank", InstitutionKind.BANK),
        "INDBNK" to InstitutionEntry("Indian Bank", InstitutionKind.BANK),
        "PSBBNK" to InstitutionEntry("Punjab & Sind Bank", InstitutionKind.BANK),
        "KARBNK" to InstitutionEntry("Karur Vysya Bank", InstitutionKind.BANK),
        "KVBBNK" to InstitutionEntry("Karur Vysya Bank", InstitutionKind.BANK),
        "FEDBNK" to InstitutionEntry("Federal Bank", InstitutionKind.BANK),
        "CSBBNK" to InstitutionEntry("CSB Bank", InstitutionKind.BANK),
        "RBLBNK" to InstitutionEntry("RBL Bank", InstitutionKind.BANK),
        "BANDBK" to InstitutionEntry("Bandhan Bank", InstitutionKind.BANK),
        "AUBANK" to InstitutionEntry("AU Small Finance Bank", InstitutionKind.BANK),
        "HSBCIN" to InstitutionEntry("HSBC India", InstitutionKind.BANK),
        "DBSBNK" to InstitutionEntry("DBS Bank India", InstitutionKind.BANK),
        "SCBANK" to InstitutionEntry("Standard Chartered", InstitutionKind.BANK),
        "CITIBK" to InstitutionEntry("Citibank India", InstitutionKind.BANK),
        "JIOPAY" to InstitutionEntry("Jio Payments Bank", InstitutionKind.WALLET),
        "PAYTMP" to InstitutionEntry("Paytm", InstitutionKind.WALLET),
        "PAYTMS" to InstitutionEntry("Paytm", InstitutionKind.WALLET),
        "PHONEP" to InstitutionEntry("PhonePe", InstitutionKind.WALLET),
        "AMZNPY" to InstitutionEntry("Amazon Pay", InstitutionKind.WALLET),
        "MOBIKW" to InstitutionEntry("Mobikwik", InstitutionKind.WALLET),
        "FREECH" to InstitutionEntry("Freecharge", InstitutionKind.WALLET),
        "PLUXEE" to InstitutionEntry("Pluxee", InstitutionKind.WALLET),
    )

    /** Direct registry lookup for reuse by other stages. */
    fun lookupInstitution(suffix: String): InstitutionEntry? =
        suffixes[suffix.trim().uppercase()]
}
