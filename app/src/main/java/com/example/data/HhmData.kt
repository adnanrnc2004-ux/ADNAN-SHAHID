package com.example.data

data class SuggestedSolution(
    val option: String,
    val text: String,
    val score: Float,
    val critique: String
)

data class LessonTopic(
    val id: Int,
    val title: String,
    val category: String,
    val iconName: String, // Material symbol icon name or mapping
    val concept: String,
    val operationalReality: String,
    val kpi: String,
    val kpiFormula: String,
    val whatIfScenario: String,
    val suggestedSolutions: List<SuggestedSolution>
)

object HhmData {
    val modules = listOf(
        LessonTopic(
            id = 1,
            title = "Optimizing OPD Flow & Bed Occupancy",
            category = "Clinical Operations",
            iconName = "local_hospital",
            concept = "Think of a busy airport terminal. The outpatient department (OPD) is the check-in counters and security lines, while the inpatient department (IPD) and wards are the boarding gates. If security is slow or gate handovers are delayed, the entire terminal gets congested.",
            operationalReality = "On a real hospital floor, managing flow requires a delicate balance between **OPD waiting times**, **Average Length of Stay (ALOS)**, and **Bed Occupancy Rate (BOR)**. If **ALOS** rises because of delayed specialist discharge orders or waiting for diagnostic reports, it triggers bed-blocking. This causes backup congestion in the Emergency Department (ED), resulting in severe **revenue leakage** and compromised patient safety.",
            kpi = "Bed Occupancy Rate (BOR) & Average Length of Stay (ALOS)",
            kpiFormula = "• BOR = (Total Occupied Bed-Days / Total Available Bed-Days) × 100\n• ALOS = Total Inpatient Days / Total Discharges",
            whatIfScenario = "A sudden seasonal dengue outbreak has pushed your hospital's Bed Occupancy Rate (BOR) to 98% with an average emergency boarding wait of 6 hours. Clinicians are hesitant to discharge recovering patients early due to relapse concerns. As a Hospital Manager, how would you handle this?",
            suggestedSolutions = listOf(
                SuggestedSolution(
                    option = "A",
                    text = "Establish an active 'Discharge Lounge' to free up ward beds immediately after discharge clearance, and implement multi-disciplinary morning rounds at 8:00 AM daily to streamline discharge planning and expedite laboratory/billing approvals.",
                    score = 9.5f,
                    critique = "Excellent operational strategy! A discharge lounge physically decants the bed while patients await medications or TPA insurance approvals. Daily morning rounds proactively align the nursing, laboratory, and billing teams to prevent late-afternoon discharge backlogs."
                ),
                SuggestedSolution(
                    option = "B",
                    text = "Issue an executive mandate ordering nursing staff to discharge any stable patient with a stay exceeding 5 days, overriding individual doctor preferences to lower BOR.",
                    score = 2.5f,
                    critique = "Critically risky move. Overriding clinical judgment creates extreme risk of readmissions, clinical neglect, and legal liability. Hospital administration must collaborate with medical leadership, never dictate clinical clearances."
                ),
                SuggestedSolution(
                    option = "C",
                    text = "Divert all incoming emergency cases to competitor facilities and freeze all OPD elective admissions until the bed occupancy falls below 80%.",
                    score = 4.0f,
                    critique = "Suboptimal. Turning away emergency patients is a serious ethical violation and damages community trust and revenue. A freeze on electives should be a last resort, managed via strategic scheduling, not an abrupt shutdown."
                )
            )
        ),
        LessonTopic(
            id = 2,
            title = "JCI & NABH Medication Safety Compliance",
            category = "Quality & Accreditation",
            iconName = "verified_user",
            concept = "Think of an airport runway with two-step security verification. Before a plane takes off, both the pilot and the tower must independently read out and confirm the checklist. Medication administration requires the same level of double-verification.",
            operationalReality = "Achieving international **JCI** or national **NABH** accreditation demands zero tolerance for look-alike sound-alike (**LASA**) medication errors. On the floor, this means implementing rigorous double-sign offs for high-alert medications (like insulin or concentrated electrolytes), maintaining locked but auditable resuscitation trolleys, and ensuring strict adherence to the **6 Rights of Medication Administration** at every bedside.",
            kpi = "Medication Error Incident Rate",
            kpiFormula = "• Medication Error Rate = (Number of Errors / Total Doses Administered) × 100\n• Near-Miss Reporting Ratio = (Reported Near-Misses / Actual Errors logged)",
            whatIfScenario = "A busy ICU nurse accidentally administers a high-alert electrolyte without obtaining a second-nurse double-signoff. The patient remains perfectly stable, but a junior medical intern witnesses the incident and reports it to you. As a Hospital Manager, how would you handle this?",
            suggestedSolutions = listOf(
                SuggestedSolution(
                    option = "A",
                    text = "Log the event immediately under a non-punitive (blame-free) reporting system. Conduct a Root Cause Analysis (RCA) to audit ICU drug layouts, verify if LASA drugs are stored separately with warnings, and conduct bedside refresher drills on high-alert double-verification.",
                    score = 9.8f,
                    critique = "Outstanding leadership! Quality systems rely on psychological safety. Punishing honest errors drives them underground, leading to catastrophic future outcomes. An RCA addresses systemic failures—like bad storage layouts—rather than scapegoating staff."
                ),
                SuggestedSolution(
                    option = "B",
                    text = "Immediately suspend the ICU nurse publicly for 3 days to send a clear message that the hospital maintains zero tolerance for safety violations.",
                    score = 2.0f,
                    critique = "Poor leadership choice. Public suspension creates a toxic culture of fear. Nurses will hide future near-misses and errors, making the clinical environment far more dangerous. Zero tolerance should target reckless behavior, not honest mistakes."
                ),
                SuggestedSolution(
                    option = "C",
                    text = "Thank the junior intern, but instruct them to keep it confidential since the patient is stable and reporting it would hurt the hospital's JCI audit score.",
                    score = 1.0f,
                    critique = "Severe ethical and operational failure. Cover-ups invite disaster. Near-misses are golden opportunities to patch quality holes before a patient is harmed. Falsifying or concealing safety lapses is a breach of trust and accreditation codes."
                )
            )
        ),
        LessonTopic(
            id = 3,
            title = "RCM, Billing Leakages & TPA Claims",
            category = "Financial Management",
            iconName = "monetization_on",
            concept = "Think of a busy restaurant where the waiter forgets to write down the extra drinks or desserts on your bill. The food was consumed, but the restaurant loses money. That is clinical billing leakage.",
            operationalReality = "In hospital finance, **revenue leakage** occurs when surgical implants, emergency room injectables, or special diagnostic procedures fail to be captured in the **Electronic Health Record (EHR)** before patient discharge. Simultaneously, delayed **TPA (Third Party Administrator)** pre-authorizations lead to extended hospital stays, high denial rates, and increased accounts receivable days.",
            kpi = "Billing Leakage Ratio & Claim Rejection Rate",
            kpiFormula = "• Billing Leakage Ratio = (Estimated Unbilled Charges / Total Billed Revenues) × 100\n• Claim Rejection Rate = (Rejected Claims / Total Claims Submitted) × 100",
            whatIfScenario = "An internal audit reveals that 12% of inpatient orthopedic surgeries have unbilled implants and consumables, costing the hospital $45,000 monthly. Surgeons claim they don't have time to fill out manual billing forms during complex surgeries. As a Hospital Manager, how would you handle this?",
            suggestedSolutions = listOf(
                SuggestedSolution(
                    option = "A",
                    text = "Deploy a barcode-scanning system within operating theaters integrated with the EHR. Assign a dedicated OT billing coordinator to scan and log implants in real-time, eliminating manual paper logging for surgeons.",
                    score = 9.6f,
                    critique = "Superb operational fix! By automating the workflow with barcode scanning, you reduce the administrative burden on clinical staff while closing billing loopholes. A dedicated coordinator ensures audit compliance."
                ),
                SuggestedSolution(
                    option = "B",
                    text = "Deduct the $45,000 monthly unbilled costs directly from the surgeons' consulting fees to force them to take responsibility for paperwork.",
                    score = 3.5f,
                    critique = "Highly adversarial. This will alienate your surgeons, who are primary clinical drivers of your hospital. Penalizing them for administrative inefficiencies rather than providing better tools will lead to clinician turnover."
                ),
                SuggestedSolution(
                    option = "C",
                    text = "Increase the base package price of all orthopedic surgeries by 15% to buffer the average leakage without changing current operational workflows.",
                    score = 4.0f,
                    critique = "Unethical and uncompetitive. Masking operational waste by overcharging compliant patients or TPAs is unsustainable. It will inflate costs, trigger insurance audits, and damage your hospital's market positioning."
                )
            )
        ),
        LessonTopic(
            id = 4,
            title = "ABC/VED Inventory Optimization",
            category = "Supply Chain",
            iconName = "shopping_cart",
            concept = "Think of your home kitchen. Rice, flour, and salt are always in stock because they are clinical essentials (vital), whereas rare, expensive truffles or saffron are ordered in tiny, exact quantities because of cost. This is strategic resource balancing.",
            operationalReality = "A hospital pharmacy must maximize its **inventory turnover ratio** to keep cash flow liquid, while guaranteeing a 0% stockout rate on life-saving medications. To achieve this, we use **ABC Analysis** (classifying inventory by cost) and **VED Analysis** (Vital, Essential, Desirable based on clinical criticality). The combination allows managers to maintain high safety stocks of Vital-Low Cost items, and tight, just-in-time control of Expensive-Desirable items.",
            kpi = "Inventory Turnover Ratio (ITR)",
            kpiFormula = "• ITR = Cost of Goods Sold / Average Inventory Value\n• Vital Stockout Rate = (OutOfStock Vital Items / Total Vital Items) × 100",
            whatIfScenario = "The cardiac ICU runs out of a vital anticoagulant (VED: 'Vital') during a weekend because the primary supplier failed to deliver on Friday. A backup supplier is willing to deliver immediately but charges a 250% price premium. As a Hospital Manager, how would you handle this?",
            suggestedSolutions = listOf(
                SuggestedSolution(
                    option = "A",
                    text = "Approve the emergency purchase at the 250% premium immediately to ensure patient safety. Subsequently, establish a dual-sourcing strategy with secondary vendors, set automatic 'Reorder Point' alarms in the pharmacy ERP, and increase safety stock for all 'Vital' category items.",
                    score = 9.7f,
                    critique = "Excellent decision! In hospital operations, saving a life always supersedes short-term budget variances. The follow-up systemic corrections—like dual-sourcing and ERP reorder automation—ensure this near-miss is never repeated."
                ),
                SuggestedSolution(
                    option = "B",
                    text = "Refuse the premium purchase to stay within your departmental monthly budget. Request clinical staff to substitute the anticoagulant with a less-effective, lower-cost alternative until Monday.",
                    score = 1.5f,
                    critique = "Severe clinical and ethical failure. Substituting vital cardiovascular drugs solely for budget reasons puts lives at immediate risk. This is a high-liability decision that breaches professional standards of care."
                ),
                SuggestedSolution(
                    option = "C",
                    text = "Instruct the ward nurses to write a prescription and ask the patient's family to search for and buy the anticoagulant from external open-market retail pharmacies.",
                    score = 3.0f,
                    critique = "Suboptimal and highly distressing. Shifting the burden of sourcing emergency, life-saving critical ICU drugs to anxious relatives is a poor reflection on hospital service quality and can cause critical treatment delays."
                )
            )
        ),
        LessonTopic(
            id = 5,
            title = "BMW Segregation & Infection Control",
            category = "Infection Control",
            iconName = "delete_sweep",
            concept = "Think of a laboratory handling toxic bio-agents. Disposing of contaminated materials in a standard kitchen trash can would spread contagion. Medical waste must be physically isolated in specific color-coded containers.",
            operationalReality = "Proper **Bio-Medical Waste (BMW)** segregation is legally mandated. We use specific color codes: **Yellow** (anatomical, infectious waste), **Red** (recyclable contaminated plastics like IV tubes), **White** (sharps and needles), and **Blue** (glass vials). Poor segregation leads to legal prosecution, high **Healthcare-Associated Infection (HAI)** rates, and needle-stick injuries among sanitary staff.",
            kpi = "BMW Segregation Audit Score & HAI Rate",
            kpiFormula = "• BMW Audit Score = (Compliant Bins Audited / Total Bins Audited) × 100\n• HAI Rate = (Hospital Acquired Infections / Total Patient Days) × 1000",
            whatIfScenario = "An environmental audit shows that Emergency Department (ED) staff are frequently discarding bloody IV lines into general black trash bins instead of the Red bags because red bins are placed far from bedside cubicles. As a Hospital Manager, how would you handle this?",
            suggestedSolutions = listOf(
                SuggestedSolution(
                    option = "A",
                    text = "Redesign the physical layout of the ED by mounting dual-bin brackets (Red + Black) directly onto each bed's IV stand or side table. Nominate bedside nurses as 'Infection Control Champions' to run peer-led weekly audits.",
                    score = 9.5f,
                    critique = "Brilliant operational approach! Compliance is a function of physical convenience. Placing the appropriate bins right at the point-of-care removes the friction that causes bad segregation. Peer audits drive long-term behavioral change."
                ),
                SuggestedSolution(
                    option = "B",
                    text = "Issue an aggressive memo stating that any nurse caught throwing clinical waste in general bins will face immediate salary deductions and formal warnings.",
                    score = 4.0f,
                    critique = "Ineffective. Punitive actions for errors caused by poor physical workflows will only foster resentment. Staff will simply hide bad disposals. Address the system architecture before accusing the human."
                ),
                SuggestedSolution(
                    option = "C",
                    text = "Instruct the outsourced housekeeping staff to manually open black trash bags and sort out the medical waste before disposal.",
                    score = 1.0f,
                    critique = "Catastrophic failure. Manual sorting of biohazard waste is illegal, highly unethical, and extremely dangerous. It exposes housekeeping personnel to needle-sticks, hepatitis, HIV, and other severe infections."
                )
            )
        ),
        LessonTopic(
            id = 6,
            title = "Informed Consent & Medical Ethics",
            category = "Medical Laws & Ethics",
            iconName = "gavel",
            concept = "Think of signing a high-stakes financial contract. You wouldn't let a random receptionist explain the legal risks and ask you to sign. The primary broker must explain every clause. In healthcare, the primary surgeon must do the same.",
            operationalReality = "Under consumer protection and healthcare acts, **Informed Consent** is not a mere paper signature; it is a communication process. Except in life-saving emergencies where 'implied consent' applies, planned procedures require the operating surgeon to counsel the patient directly, explaining the nature of the surgery, specific risks, success rates, and alternatives.",
            kpi = "Informed Consent Audit Compliance Rate",
            kpiFormula = "• Consent Compliance Rate = (Audited Charts with Valid Doctor Consent / Total Charts Audited) × 100",
            whatIfScenario = "An elective knee surgery is scheduled for 9:00 AM tomorrow. The surgeon, running late, instructs the nursing intern to get the patient's signature on the standard consent form. The patient signs but admits they do not understand the risks. As a Hospital Manager, how would you handle this?",
            suggestedSolutions = listOf(
                SuggestedSolution(
                    option = "A",
                    text = "Halt the pre-operative checklist. Require the primary surgeon to conduct a bedside counseling session with the patient and family to explain the procedure and obtain consent directly. Re-establish that informed consent counseling is non-delegable to junior nursing staff.",
                    score = 9.8f,
                    critique = "Perfect legal and ethical execution! A nursing intern cannot legally counsel a patient on surgical risks. Halting the checklist protects the patient's autonomy, secures the hospital against massive litigation, and reinforces professional standards."
                ),
                SuggestedSolution(
                    option = "B",
                    text = "Allow the surgery to proceed since the signature is already obtained on the paper, avoiding theater delays and keeping the surgeon pleased.",
                    score = 1.5f,
                    critique = "Major legal liability. If the patient suffers a known complication, they can successfully sue for battery or medical negligence. A signature without a documented counseling discussion by the surgeon is legally invalid."
                ),
                SuggestedSolution(
                    option = "C",
                    text = "Have the anesthesiologist explain both the anesthetic AND the orthopedic surgical risks to the patient in the OT holding bay just before sedation.",
                    score = 3.5f,
                    critique = "Suboptimal and legally weak. The anesthesiologist can only consent for anesthesia risks, not orthopedic surgical details. Squeezing consent into the holding bay while the patient is anxious or pre-medicated violates the standard of voluntary, un-coerced consent."
                )
            )
        )
    )
}
