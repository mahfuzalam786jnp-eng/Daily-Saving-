package com.example.data.model

object StaticFintechCatalog {

    val upiModules = listOf(
        IntegrationModuleSpec(
            id = "upi_id",
            title = "UPI ID Manager",
            subtitle = "Virtual Payment Address preview & bank handle mapping",
            integrationPartner = "NPCI UPI 2.0 / Sponsor PSP Bank",
            regulatoryRequirement = "PSP bank sponsorship & NPCI VPA registration API required before live handles activate.",
            inputLabel = "Preferred UPI Prefix",
            inputHint = "e.g. 9876543210"
        ),
        IntegrationModuleSpec(
            id = "send_money",
            title = "Send Money",
            subtitle = "P2P UPI / Mobile transfer gateway",
            integrationPartner = "NPCI Unified Payments Interface (PSP)",
            regulatoryRequirement = "Real money transfers remain disabled until authorized PSP bank API & NPCI CL (Common Library) certification.",
            inputLabel = "Recipient UPI ID or +91 Mobile",
            inputHint = "name@bank or 9876543210"
        ),
        IntegrationModuleSpec(
            id = "receive_money",
            title = "Receive Money",
            subtitle = "Incoming UPI collect & QR acceptance",
            integrationPartner = "NPCI Collect & QR Settlement Rail",
            regulatoryRequirement = "Requires verified VPA settlement account with an RBI-licensed partner bank.",
            inputLabel = "Expected Amount (INR)",
            inputHint = "500"
        ),
        IntegrationModuleSpec(
            id = "scan_qr",
            title = "Scan / Inspect UPI QR",
            subtitle = "Parse & validate BharatQR / UPI payment URIs safely",
            integrationPartner = "NPCI UPI QR Specification (upi://pay)",
            regulatoryRequirement = "QR URI inspection works locally; live PIN-authenticated debit requires NPCI Common Library.",
            inputLabel = "Paste UPI QR Payload (upi://pay?...)",
            inputHint = "upi://pay?pa=merchant@bank&pn=Store&am=250"
        ),
        IntegrationModuleSpec(
            id = "my_qr",
            title = "My Personal QR Code",
            subtitle = "Shareable Daily Saving QR preview",
            integrationPartner = "NPCI Static / Dynamic QR Standard",
            regulatoryRequirement = "Displays integration-ready UPI URI matrix. Real settlement activates post PSP approval.",
            inputLabel = "Custom Amount Tag (Optional)",
            inputHint = "250"
        ),
        IntegrationModuleSpec(
            id = "link_bank",
            title = "Link Bank Account",
            subtitle = "NPCI bank discovery & SIM-binding flow",
            integrationPartner = "NPCI Bank Discovery / Account Aggregator",
            regulatoryRequirement = "Requires device SIM binding & sponsor bank NPCI certification. Never stores banking passwords or PINs.",
            inputLabel = "Bank Name & Last 4 Digits",
            inputHint = "State Bank of India • 4321"
        ),
        IntegrationModuleSpec(
            id = "bank_balance",
            title = "Bank Balance Check",
            subtitle = "Encrypted NPCI balance enquiry rail",
            integrationPartner = "NPCI ReqBalEnq via Common Library",
            regulatoryRequirement = "Balance enquiry requires live NPCI CL encrypted PIN entry; Daily Saving never stores UPI PINs.",
            inputLabel = "Linked Account Reference",
            inputHint = "XXXX4321"
        ),
        IntegrationModuleSpec(
            id = "payment_requests",
            title = "Payment Requests",
            subtitle = "Create & track UPI collect requests",
            integrationPartner = "NPCI Collect Request API",
            regulatoryRequirement = "Real collect notifications dispatch only after PSP onboarding.",
            inputLabel = "Payer UPI ID",
            inputHint = "friend@okbank"
        ),
        IntegrationModuleSpec(
            id = "refund_tracking",
            title = "Refund Tracking",
            subtitle = "Track dispute & sandbox refund timelines",
            integrationPartner = "NPCI UDIR (Unified Dispute & Issue Resolution)",
            regulatoryRequirement = "Demo ledger refunds can be inspected immediately; live UDIR webhooks require PSP integration.",
            inputLabel = "Transaction Reference ID",
            inputHint = "DSDEMO..."
        ),
        IntegrationModuleSpec(
            id = "upi_circle",
            title = "UPI Circle",
            subtitle = "Delegated family & trusted-contact spending limits",
            integrationPartner = "NPCI UPI Circle Delegated Payments",
            regulatoryRequirement = "Requires NPCI UPI Circle PSP enablement and primary holder mandate.",
            inputLabel = "Secondary Member +91 Mobile",
            inputHint = "9876543210"
        ),
        IntegrationModuleSpec(
            id = "upi_autopay",
            title = "UPI AutoPay",
            subtitle = "Recurring e-Mandate for saving & utility schedules",
            integrationPartner = "NPCI UPI AutoPay Mandate Engine",
            regulatoryRequirement = "Recurring bank debits require live NPCI e-Mandate consent.",
            inputLabel = "Monthly Mandate Cap (INR)",
            inputHint = "2000"
        ),
        IntegrationModuleSpec(
            id = "rupay_upi",
            title = "RuPay Credit Card on UPI",
            subtitle = "Link & pay merchants using RuPay Credit on UPI",
            integrationPartner = "NPCI RuPay Credit-on-UPI Rail",
            regulatoryRequirement = "Requires issuer bank & NPCI merchant MCC integration.",
            inputLabel = "Issuer Bank Name",
            inputHint = "HDFC / SBI / ICICI RuPay"
        ),
        IntegrationModuleSpec(
            id = "upi_intl",
            title = "UPI International",
            subtitle = "Cross-border merchant QR payments in supported countries",
            integrationPartner = "NIPL (NPCI International Payments)",
            regulatoryRequirement = "Requires FEMA-compliant issuer bank activation & live FX settlement.",
            inputLabel = "Destination Country",
            inputHint = "UAE / Singapore / Mauritius"
        ),
    )

    val bbpsModules = listOf(
        IntegrationModuleSpec(
            id = "mobile_recharge",
            title = "Mobile Recharge",
            subtitle = "Prepaid Jio, Airtel, Vi & BSNL plans",
            integrationPartner = "NPCI Bharat BillPay (BBPS) Operating Unit",
            regulatoryRequirement = "Live recharge execution requires an authorized BBPS BOU/COU partner integration.",
            inputLabel = "10-Digit Mobile Number",
            inputHint = "9876543210"
        ),
        IntegrationModuleSpec(
            id = "dth_recharge",
            title = "DTH Recharge",
            subtitle = "Tata Play, Airtel Digital TV, Dish TV, d2h",
            integrationPartner = "NPCI Bharat BillPay (BBPS)",
            regulatoryRequirement = "Live DTH top-up disabled until authorized BBPS biller API onboarding.",
            inputLabel = "Subscriber / VC Number",
            inputHint = "1045892310"
        ),
        IntegrationModuleSpec(
            id = "electricity",
            title = "Electricity Bills",
            subtitle = "State DISCOMs & urban power boards",
            integrationPartner = "BBPS Utility Biller Fetch & Pay",
            regulatoryRequirement = "Live bill fetch and settlement await BBPS Operating Unit authorization.",
            inputLabel = "Consumer / CA Number",
            inputHint = "CA-908123456"
        ),
        IntegrationModuleSpec(
            id = "water",
            title = "Water Bills",
            subtitle = "Municipal & Jal Board water utilities",
            integrationPartner = "BBPS Municipal Utility Rail",
            regulatoryRequirement = "Requires BBPS partner credentials for live municipal settlement.",
            inputLabel = "K-Number / Connection ID",
            inputHint = "WTR-440291"
        ),
        IntegrationModuleSpec(
            id = "gas",
            title = "Piped Gas & LPG",
            subtitle = "IGL, MGL, Adani Gas & LPG booking",
            integrationPartner = "BBPS Gas Distribution Network",
            regulatoryRequirement = "Disabled until authorized BBPS partner webhook setup.",
            inputLabel = "BP Number / Consumer ID",
            inputHint = "BP-77819201"
        ),
        IntegrationModuleSpec(
            id = "broadband",
            title = "Broadband & Fiber",
            subtitle = "Airtel Xstream, JioFiber, ACT, BSNL",
            integrationPartner = "BBPS Telecom & Broadband",
            regulatoryRequirement = "Requires authorized BBPS telecom aggregator integration.",
            inputLabel = "Account / Landline ID",
            inputHint = "011-40921882"
        ),
        IntegrationModuleSpec(
            id = "fastag",
            title = "FASTag Recharge",
            subtitle = "NHAI NETC toll tag top-up",
            integrationPartner = "NETC / BBPS FASTag Issuer Rail",
            regulatoryRequirement = "Requires NETC-certified bank or BBPS partner integration.",
            inputLabel = "Vehicle Registration Number",
            inputHint = "MH12AB1234"
        ),
        IntegrationModuleSpec(
            id = "postpaid",
            title = "Postpaid Mobile Bills",
            subtitle = "Monthly corporate & family postpaid billing",
            integrationPartner = "BBPS Telecom Postpaid",
            regulatoryRequirement = "Live bill settlement disabled pending BBPS partner approval.",
            inputLabel = "Postpaid Mobile Number",
            inputHint = "9876543210"
        ),
    )

    val regulatedServices = listOf(
        IntegrationModuleSpec(
            id = "digital_gold",
            title = "Digital Gold (24K)",
            subtitle = "999.9 purity vault bullion education & preview",
            integrationPartner = "MMTC-PAMP / SafeGold Vault Partner",
            regulatoryRequirement = "Informational Only — Bullion custody & trading require regulated vault partner integration.",
            inputLabel = "Illustrative Allocation (INR)",
            inputHint = "500"
        ),
        IntegrationModuleSpec(
            id = "insurance",
            title = "Insurance Protection",
            subtitle = "Term life, health & micro-pocket cover overview",
            integrationPartner = "IRDAI-Licensed Insurance Broker / Insurer",
            regulatoryRequirement = "Disabled — Policy issuance requires IRDAI corporate agency or broking license.",
            inputLabel = "Coverage Goal (INR)",
            inputHint = "500000"
        ),
        IntegrationModuleSpec(
            id = "personal_loans",
            title = "Personal Loans",
            subtitle = "RBI Digital Lending Guidelines transparent APR preview",
            integrationPartner = "RBI-Regulated NBFC / Scheduled Bank",
            regulatoryRequirement = "Disabled — Credit underwriting & KFS require RBI-licensed NBFC/Bank partner.",
            inputLabel = "Informational Loan Amount (INR)",
            inputHint = "50000"
        ),
        IntegrationModuleSpec(
            id = "mutual_funds",
            title = "Mutual Funds & SIPs",
            subtitle = "SEBI-regulated direct plan SIP awareness",
            integrationPartner = "SEBI RIA / AMFI Registered Distributor + BSE StAR MF",
            regulatoryRequirement = "Disabled — Mutual fund orders require SEBI/AMFI registration & RTA integration.",
            inputLabel = "Monthly SIP Illustration (INR)",
            inputHint = "1000"
        ),
        IntegrationModuleSpec(
            id = "share_market",
            title = "Share Market & ETFs",
            subtitle = "NSE / BSE equity literacy & risk disclosures",
            integrationPartner = "SEBI-Registered Stock Broker",
            regulatoryRequirement = "Disabled — Demat & equity order routing require SEBI broker licensing.",
            inputLabel = "Watchlist Symbol",
            inputHint = "NIFTYBEES"
        ),
        IntegrationModuleSpec(
            id = "credit_score",
            title = "Credit Score Insights",
            subtitle = "CIBIL / Experian score health factors",
            integrationPartner = "RBI-Licensed Credit Information Company (CIC)",
            regulatoryRequirement = "Informational Only — Soft-pull bureau reports require licensed CIC API agreement.",
            inputLabel = "Target Credit Habits",
            inputHint = "On-time bills & <30% utilization"
        ),
    )

    val educationLessons = listOf(
        FinancialEducationLesson(
            id = "edu_1",
            title = "The 50 / 30 / 20 Daily Saving Rule",
            duration = "4 min read",
            tag = "Budgeting",
            summary = "Build consistent daily saving micro-habits before lifestyle inflation absorbs your paycheck.",
            keyTakeaways = listOf(
                "Allocate 50% to essentials, 30% to discretionary lifestyle, and 20% to savings goals.",
                "Even ₹50–₹100 saved daily compounds into ₹18,250–₹36,500 a year before returns.",
                "Keep emergency funds separate from short-term festival or gadget goals."
            )
        ),
        FinancialEducationLesson(
            id = "edu_2",
            title = "Emergency Fund: 3 to 6 Months Runway",
            duration = "5 min read",
            tag = "Safety Net",
            summary = "Protect yourself from high-interest debt by building a liquid emergency buffer first.",
            keyTakeaways = listOf(
                "Calculate your monthly bare-minimum rent, groceries, utilities, and EMI.",
                "Use Daily Saving's Emergency goal tracker to break a 6-month target into daily steps.",
                "Only keep real funds in RBI-insured bank accounts or authorized liquid instruments."
            )
        ),
        FinancialEducationLesson(
            id = "edu_3",
            title = "UPI & Digital Payment Safety Checklist",
            duration = "3 min read",
            tag = "Security",
            summary = "How to spot collect-request scams, fake QR links, and protect your banking PIN.",
            keyTakeaways = listOf(
                "You NEVER enter a UPI PIN to receive money — PIN is strictly for debiting funds.",
                "Always verify the payee name and upi://pay parameters before approving any mandate.",
                "Legitimate fintech apps never store your UPI PIN, CVV, OTP, or netbanking password."
            )
        ),
        FinancialEducationLesson(
            id = "edu_4",
            title = "Understanding Credit Score Factors",
            duration = "4 min read",
            tag = "Credit Health",
            summary = "Payment history (35%) and credit utilization (<30%) drive long-term borrowing eligibility.",
            keyTakeaways = listOf(
                "Pay postpaid, electricity, and card dues before the statement due date.",
                "Avoid submitting multiple simultaneous loan applications.",
                "Review your official CIC credit report once a year for unauthorized inquiries."
            )
        ),
    )

    val faqs = listOf(
        FaqItem(
            question = "Is the Daily Saving wallet real money?",
            answer = "No. Until RBI Prepaid Payment Instrument (PPI) authorization and partner bank agreements are completed, the wallet operates strictly as a Demo Sandbox Wallet for tracking and testing."
        ),
        FaqItem(
            question = "Are my Daily Saving goals a bank deposit or Fixed Deposit?",
            answer = "No. Daily, Weekly, and Monthly Saving Plans in this app are personal goal-tracking ledgers. They are clearly separated from regulated bank deposits, RDs, or SEBI investment products."
        ),
        FaqItem(
            question = "Does Daily Saving store my UPI PIN, OTP, or banking passwords?",
            answer = "Never. Daily Saving strictly prohibits storing UPI PINs, OTP codes, or banking passwords in Firestore or device storage."
        ),
        FaqItem(
            question = "Why are UPI transfers, BBPS billers, Loans, and Mutual Funds disabled?",
            answer = "Real financial transactions require active NPCI/PSP bank certification, BBPS operating unit onboarding, and RBI/SEBI/IRDAI regulatory approvals. We never simulate fake real-money payments."
        ),
        FaqItem(
            question = "How do I verify my +91 Indian mobile number?",
            answer = "You can verify via Firebase Phone Authentication (+91 OTP with reCAPTCHA protection) on the login screen or link/update your mobile number from your Profile settings once Phone Auth is active in Firebase."
        ),
    )
}
