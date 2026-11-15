package com.monitracker.app.data.sms

/**
 * Realistic Indian bank / UPI SMS used by the "Load sample data" debugging
 * tool in Settings. These go through the exact same pipeline as real SMS
 * (dedup, parser, auto-categorizer, DB insert), so if any of them fails to
 * produce a transaction the parser needs work.
 */
val samplePaymentSms = listOf(
    "Rs. 1,250.00 debited from A/C XX1234 on 14-11-2026 towards Swiggy order #SW123. Not you? Call 18001234",
    "INR 599 spent on ICICI card XX9876 at Netflix on 12-11-2026. Avl Lmt INR 45,000",
    "Your A/C XX1234 is credited by Rs. 25,000.00 on 10-11-2026 (SALARY NOV). - HDFC Bank",
    "You have paid Rs. 250 to zomato@paytm via UPI on 14-11-2026. -Paytm",
    "Rs. 99 debited towards Netflix subscription autopay on 11-11-2026",
    "Amount Rs. 450.00 debited from A/C **2233 towards Amazon Pay India on 09-11-2026",
    "Rs. 500 credited to your A/C XX1234 via UPI from rahul@ybl on 08-11-2026",
    "Dear Customer, Rs. 1,299.00 spent on Flipkart order FLK123 on 07-11-2026",
    "Rs. 300.00 withdrawn from ATM XX12 PUNE on 05-11-2026. Avl Bal Rs. 8,500.00",
    "Rs. 1,145 debited towards MSEDCL electricity bill XX123 on 04-11-2026",
    "Payment of Rs. 239 done for Jio mobile recharge 98XXXXXX12 on 03-11-2026",
    "Rs. 180.00 paid via UPI to OLACABS for ride on 02-11-2026"
)
