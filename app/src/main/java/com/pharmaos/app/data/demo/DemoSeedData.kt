package com.pharmaos.app.data.demo

import com.pharmaos.app.data.model.AdminActivityLog
import com.pharmaos.app.data.model.BatchRecord
import com.pharmaos.app.data.model.BrandProduct
import com.pharmaos.app.data.model.ComplaintPriority
import com.pharmaos.app.data.model.ComplaintStatus
import com.pharmaos.app.data.model.ComplaintTicket
import com.pharmaos.app.data.model.DocumentSubmission
import com.pharmaos.app.data.model.DosageFormOffering
import com.pharmaos.app.data.model.ManufacturerProduct
import com.pharmaos.app.data.model.OrderLineItem
import com.pharmaos.app.data.model.OrderRecord
import com.pharmaos.app.data.model.OrderStatus
import com.pharmaos.app.data.model.OrderStatusEvent
import com.pharmaos.app.data.model.StockReservation
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.data.model.VerificationStatus
import java.time.LocalDate

object DemoSeedData {

    private fun dateOffset(days: Long): String = LocalDate.now().plusDays(days).toString()

    val demoAccounts: List<UserAccount> = listOf(
        UserAccount(
            userId = 101,
            fullName = "Dr. Rajesh Kulkarni",
            organizationName = "Vanguard API & Generics Pvt. Ltd.",
            username = "vanguard_mfg",
            email = "ops@vanguardgenerics.demo",
            phone = "9820112233",
            address = "Plot G-42, MIDC Industrial Estate, Tarapur, Maharashtra 401506",
            contactPersonName = "Rajesh Kulkarni",
            contactPersonPhone = "9820112233",
            role = UserRole.MANUFACTURER,
            licenseNumber = "MH-MFG-2024-8841",
            secondaryRegistrationId = "WHO-GMP-IND-4421",
            attachedDocuments = listOf("vanguard_gmp_cert.pdf", "mfg_form25_license.pdf"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        UserAccount(
            userId = 102,
            fullName = "Ananya Deshmukh",
            organizationName = "Apex Synthesis Laboratories",
            username = "apex_synth",
            email = "supply@apexsynthesis.demo",
            phone = "9845022334",
            address = "Unit 18, Pharma SEZ, Genome Valley, Hyderabad, Telangana 500078",
            contactPersonName = "Ananya Deshmukh",
            contactPersonPhone = "9845022334",
            role = UserRole.MANUFACTURER,
            licenseNumber = "TS-MFG-2023-3109",
            secondaryRegistrationId = "ISO-9001-PH-9012",
            attachedDocuments = listOf("apex_iso_cert.pdf", "apex_fda_approval.pdf"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        UserAccount(
            userId = 103,
            fullName = "Vikramaditya Nair",
            organizationName = "Helios ChemPharma Works",
            username = "helios_chem",
            email = "dispatch@helioschem.demo",
            phone = "9898114455",
            address = "Survey 112, Ankleshwar GIDC, Bharuch, Gujarat 393002",
            contactPersonName = "Vikramaditya Nair",
            contactPersonPhone = "9898114455",
            role = UserRole.MANUFACTURER,
            licenseNumber = "GJ-MFG-2025-1190",
            secondaryRegistrationId = "GMP-GJ-5518",
            attachedDocuments = listOf("helios_mfg_license.pdf"),
            verificationStatus = VerificationStatus.PENDING
        ),
        UserAccount(
            userId = 104,
            fullName = "Meera Krishnan",
            organizationName = "NovaGenix Pilot Unit (New Account)",
            username = "novagenix_empty",
            email = "pilot@novagenix.demo",
            phone = "9811009988",
            address = "Plot 9, Pharma Park, Baddi, Himachal Pradesh 173205",
            contactPersonName = "Meera Krishnan",
            contactPersonPhone = "9811009988",
            role = UserRole.MANUFACTURER,
            licenseNumber = "HP-MFG-2026-0042",
            secondaryRegistrationId = "PENDING-GMP",
            attachedDocuments = listOf("novagenix_application.pdf"),
            verificationStatus = VerificationStatus.PENDING,
            isEmptyDemoProfile = true
        ),
        UserAccount(
            userId = 201,
            fullName = "Siddharth Mehta",
            organizationName = "MedCore Formulations Ltd.",
            username = "medcore_brand",
            email = "procurement@medcore.demo",
            phone = "9820445566",
            address = "Tower B, 6th Floor, Corporate Pharma Park, Andheri East, Mumbai 400093",
            contactPersonName = "Siddharth Mehta",
            contactPersonPhone = "9820445566",
            role = UserRole.BRAND,
            licenseNumber = "MH-BRD-2024-5521",
            secondaryRegistrationId = "TM-27-MEDCORE",
            attachedDocuments = listOf("medcore_wholesale_20B.pdf", "medcore_trademark_reg.pdf"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        UserAccount(
            userId = 202,
            fullName = "Priya Subramanian",
            organizationName = "Zenith BioCare Pharma",
            username = "zenith_biocare",
            email = "trade@zenithbiocare.demo",
            phone = "9840123456",
            address = "44 Industrial Corridor, Guindy, Chennai, Tamil Nadu 600032",
            contactPersonName = "Priya Subramanian",
            contactPersonPhone = "9840123456",
            role = UserRole.BRAND,
            licenseNumber = "TN-BRD-2023-7780",
            secondaryRegistrationId = "TM-27-ZENITH",
            attachedDocuments = listOf("zenith_form21B.pdf"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        UserAccount(
            userId = 301,
            fullName = "Rohan Agarwal",
            organizationName = "Metro Medico Distributors",
            username = "metro_medico",
            email = "orders@metromedico.demo",
            phone = "9831098765",
            address = "Godown 14, Wholesale Drug Market, Bhagirath Palace, Delhi 110006",
            contactPersonName = "Rohan Agarwal",
            contactPersonPhone = "9831098765",
            role = UserRole.STOCKIST,
            licenseNumber = "DL-STK-20B-4410",
            secondaryRegistrationId = "GST-07AABCM4410D1Z5",
            attachedDocuments = listOf("metro_drug_license_20b_21b.pdf", "metro_cold_storage.pdf"),
            verificationStatus = VerificationStatus.APPROVED
        ),
        UserAccount(
            userId = 302,
            fullName = "Kavita Joshi",
            organizationName = "Central Lifeline Stockists",
            username = "lifeline_stockist",
            email = "desk@lifelinestockist.demo",
            phone = "9826011223",
            address = "Dawa Bazaar Complex, Shop 88, Indore, Madhya Pradesh 452001",
            contactPersonName = "Kavita Joshi",
            contactPersonPhone = "9826011223",
            role = UserRole.STOCKIST,
            licenseNumber = "MP-STK-20B-1192",
            secondaryRegistrationId = "GST-23AABCL1192R1Z2",
            attachedDocuments = listOf("lifeline_license.pdf"),
            verificationStatus = VerificationStatus.REJECTED
        ),
        UserAccount(
            userId = 401,
            fullName = "Arjun Verma",
            organizationName = "PharmaOS Compliance Office",
            username = "pharmaos_admin",
            email = "compliance@pharmaos.demo",
            phone = "9800000401",
            address = "PharmaOS Governance Wing, Sector 18, Gurugram, Haryana 122015",
            contactPersonName = "Arjun Verma",
            contactPersonPhone = "9800000401",
            role = UserRole.ADMINISTRATOR,
            licenseNumber = "ADMIN-GOV-001",
            secondaryRegistrationId = "AUDIT-LEVEL-4",
            attachedDocuments = listOf("admin_charter.pdf"),
            verificationStatus = VerificationStatus.APPROVED
        )
    )

    val manufacturerProducts: List<ManufacturerProduct> = listOf(
        ManufacturerProduct(
            productId = "MFG_PARA",
            manufacturerId = 101,
            manufacturerName = "Vanguard API & Generics Pvt. Ltd.",
            genericName = "Paracetamol",
            saltComposition = "Acetaminophen IP",
            casNumber = "103-90-2",
            chemicalGrade = "IP / BP",
            purityPercentage = 99.6,
            leadTimeDays = 5,
            regulatoryCertificates = listOf("WHO-GMP", "CoA-Batch", "IP-2022"),
            forms = listOf(
                DosageFormOffering("MFG_101_TAB", "MFG_PARA", "Tablet", "650 mg (Uncoated Bulk)", 18.50, 50),
                DosageFormOffering("MFG_101_SYR", "MFG_PARA", "Syrup", "250 mg/5 ml (Bulk Carboy)", 42.00, 20),
                DosageFormOffering("MFG_101_INJ", "MFG_PARA", "Injection", "1000 mg/100 ml IV Vial", 64.00, 25)
            )
        ),
        ManufacturerProduct(
            productId = "MFG_PARA_APEX",
            manufacturerId = 102,
            manufacturerName = "Apex Synthesis Laboratories",
            genericName = "Paracetamol",
            saltComposition = "Acetaminophen IP",
            casNumber = "103-90-2",
            chemicalGrade = "USP / EP",
            purityPercentage = 99.8,
            leadTimeDays = 4,
            regulatoryCertificates = listOf("USFDA-DMF", "WHO-GMP"),
            forms = listOf(
                DosageFormOffering("MFG_102_TAB", "MFG_PARA_APEX", "Tablet", "650 mg (Film-Coated Bulk)", 19.75, 40),
                DosageFormOffering("MFG_102_SYR", "MFG_PARA_APEX", "Syrup", "250 mg/5 ml", 40.50, 30)
            )
        ),
        ManufacturerProduct(
            productId = "MFG_PARA_HELIOS",
            manufacturerId = 103,
            manufacturerName = "Helios ChemPharma Works",
            genericName = "Paracetamol",
            saltComposition = "Acetaminophen IP",
            casNumber = "103-90-2",
            chemicalGrade = "IP",
            purityPercentage = 99.2,
            leadTimeDays = 7,
            regulatoryCertificates = listOf("GMP-GJ"),
            forms = listOf(
                DosageFormOffering("MFG_103_TAB", "MFG_PARA_HELIOS", "Tablet", "650 mg", 17.80, 100)
            )
        ),
        ManufacturerProduct(
            productId = "MFG_AMOX",
            manufacturerId = 101,
            manufacturerName = "Vanguard API & Generics Pvt. Ltd.",
            genericName = "Amoxicillin",
            saltComposition = "Amoxicillin Trihydrate IP",
            casNumber = "61336-70-7",
            chemicalGrade = "IP / USP",
            purityPercentage = 99.4,
            leadTimeDays = 6,
            regulatoryCertificates = listOf("WHO-GMP", "Beta-Lactam Facility"),
            forms = listOf(
                DosageFormOffering("MFG_101_AMOX_CAP", "MFG_AMOX", "Capsule", "500 mg", 34.00, 40),
                DosageFormOffering("MFG_101_AMOX_DT", "MFG_AMOX", "Tablet", "250 mg Dispersible", 26.50, 50)
            )
        ),
        ManufacturerProduct(
            productId = "MFG_AMOX_APEX",
            manufacturerId = 102,
            manufacturerName = "Apex Synthesis Laboratories",
            genericName = "Amoxicillin",
            saltComposition = "Amoxicillin Trihydrate IP",
            casNumber = "61336-70-7",
            chemicalGrade = "EP",
            purityPercentage = 99.5,
            leadTimeDays = 5,
            regulatoryCertificates = listOf("EU-GMP"),
            forms = listOf(
                DosageFormOffering("MFG_102_AMOX_CAP", "MFG_AMOX_APEX", "Capsule", "500 mg", 35.25, 30)
            )
        ),
        ManufacturerProduct(
            productId = "MFG_MET",
            manufacturerId = 101,
            manufacturerName = "Vanguard API & Generics Pvt. Ltd.",
            genericName = "Metformin Hydrochloride",
            saltComposition = "Metformin HCl IP",
            casNumber = "1115-70-4",
            chemicalGrade = "IP",
            purityPercentage = 99.7,
            leadTimeDays = 4,
            regulatoryCertificates = listOf("WHO-GMP"),
            forms = listOf(
                DosageFormOffering("MFG_101_MET_TAB", "MFG_MET", "Tablet", "500 mg SR", 15.20, 60)
            )
        ),
        ManufacturerProduct(
            productId = "MFG_AZI",
            manufacturerId = 102,
            manufacturerName = "Apex Synthesis Laboratories",
            genericName = "Azithromycin",
            saltComposition = "Azithromycin Dihydrate IP",
            casNumber = "117772-70-0",
            chemicalGrade = "USP",
            purityPercentage = 99.3,
            leadTimeDays = 6,
            regulatoryCertificates = listOf("WHO-GMP", "CoA"),
            forms = listOf(
                DosageFormOffering("MFG_102_AZI_TAB", "MFG_AZI", "Tablet", "500 mg", 48.00, 25)
            )
        ),
        ManufacturerProduct(
            productId = "MFG_ATOR",
            manufacturerId = 101,
            manufacturerName = "Vanguard API & Generics Pvt. Ltd.",
            genericName = "Atorvastatin",
            saltComposition = "Atorvastatin Calcium IP",
            casNumber = "134523-03-8",
            chemicalGrade = "IP / USP",
            purityPercentage = 99.5,
            leadTimeDays = 5,
            regulatoryCertificates = listOf("WHO-GMP"),
            forms = listOf(
                DosageFormOffering("MFG_101_ATOR_TAB", "MFG_ATOR", "Tablet", "20 mg", 29.00, 30)
            )
        )
    )

    val brandProducts: List<BrandProduct> = listOf(
        BrandProduct(
            skuId = "BR_101",
            brandUserId = 201,
            brandOwnerName = "MedCore Formulations Ltd.",
            brandProductName = "CorePara 650",
            genericName = "Paracetamol",
            saltComposition = "Paracetamol",
            drugStrengthMg = 650,
            dosageForm = "Tablet",
            therapeuticCategory = "Analgesic & Antipyretic",
            unitPrice = 28.50,
            minOrderQuantity = 10,
            schemeDetails = "Buy 20 boxes get 2 boxes free",
            imageLabels = listOf("Blister Pack Front", "Outer Carton 10x15")
        ),
        BrandProduct(
            skuId = "BR_102",
            brandUserId = 202,
            brandOwnerName = "Zenith BioCare Pharma",
            brandProductName = "ZeniMol 650",
            genericName = "Paracetamol",
            saltComposition = "Paracetamol",
            drugStrengthMg = 650,
            dosageForm = "Tablet",
            therapeuticCategory = "Analgesic & Antipyretic",
            unitPrice = 26.80,
            minOrderQuantity = 20,
            schemeDetails = "5% trade discount on 50+ boxes",
            imageLabels = listOf("ZeniMol Strip Mockup")
        ),
        BrandProduct(
            skuId = "BR_103",
            brandUserId = 201,
            brandOwnerName = "MedCore Formulations Ltd.",
            brandProductName = "CoreMox 500",
            genericName = "Amoxicillin",
            saltComposition = "Amoxicillin",
            drugStrengthMg = 500,
            dosageForm = "Capsule",
            therapeuticCategory = "Antibiotic (Penicillin)",
            unitPrice = 54.00,
            minOrderQuantity = 10,
            schemeDetails = "Buy 10 strips get 1 strip free",
            imageLabels = listOf("Alu-Alu Pack", "Batch Seal Label")
        ),
        BrandProduct(
            skuId = "BR_104",
            brandUserId = 202,
            brandOwnerName = "Zenith BioCare Pharma",
            brandProductName = "AmoxiZen 500",
            genericName = "Amoxicillin",
            saltComposition = "Amoxicillin",
            drugStrengthMg = 500,
            dosageForm = "Capsule",
            therapeuticCategory = "Antibiotic (Penicillin)",
            unitPrice = 51.50,
            minOrderQuantity = 15,
            schemeDetails = null,
            imageLabels = listOf("AmoxiZen Bottle Pack")
        ),
        BrandProduct(
            skuId = "BR_105",
            brandUserId = 201,
            brandOwnerName = "MedCore Formulations Ltd.",
            brandProductName = "GlycoCore SR 500",
            genericName = "Metformin Hydrochloride",
            saltComposition = "Metformin Hydrochloride",
            drugStrengthMg = 500,
            dosageForm = "Tablet",
            therapeuticCategory = "Anti-Diabetic",
            unitPrice = 24.00,
            minOrderQuantity = 15,
            schemeDetails = "Free cold-chain transit on 100+ units",
            imageLabels = listOf("Sustained Release Strip")
        ),
        BrandProduct(
            skuId = "BR_106",
            brandUserId = 202,
            brandOwnerName = "Zenith BioCare Pharma",
            brandProductName = "AzithroZen 500",
            genericName = "Azithromycin",
            saltComposition = "Azithromycin",
            drugStrengthMg = 500,
            dosageForm = "Tablet",
            therapeuticCategory = "Macrolide Antibiotic",
            unitPrice = 74.00,
            minOrderQuantity = 10,
            schemeDetails = "Buy 12 packs get 1 free",
            imageLabels = listOf("AzithroZen 5-Tab Carton")
        )
    )

    val batches: List<BatchRecord> = listOf(
        // Manufacturer 101 batches (includes 100-unit Paracetamol Tablet demo scenario baseline + near expiry)
        BatchRecord(
            batchId = "B_M101_1",
            skuId = "MFG_101_TAB",
            ownerUserId = 101,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Paracetamol 650 mg (Tablet)",
            supplierName = "Vanguard API & Generics Pvt. Ltd.",
            batchNumber = "VG-PAR-2601",
            manufacturingDate = dateOffset(-90),
            expiryDate = dateOffset(420),
            physicalQuantity = 100
        ),
        BatchRecord(
            batchId = "B_M101_2",
            skuId = "MFG_101_SYR",
            ownerUserId = 101,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Paracetamol 250 mg/5 ml (Syrup)",
            supplierName = "Vanguard API & Generics Pvt. Ltd.",
            batchNumber = "VG-SYR-2602",
            manufacturingDate = dateOffset(-200),
            expiryDate = dateOffset(18),
            physicalQuantity = 80
        ),
        BatchRecord(
            batchId = "B_M101_3",
            skuId = "MFG_101_INJ",
            ownerUserId = 101,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Paracetamol 1000 mg/100 ml (Injection)",
            supplierName = "Vanguard API & Generics Pvt. Ltd.",
            batchNumber = "VG-INJ-2603",
            manufacturingDate = dateOffset(-60),
            expiryDate = dateOffset(300),
            physicalQuantity = 140
        ),
        BatchRecord(
            batchId = "B_M101_4",
            skuId = "MFG_101_AMOX_CAP",
            ownerUserId = 101,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Amoxicillin 500 mg (Capsule)",
            supplierName = "Vanguard API & Generics Pvt. Ltd.",
            batchNumber = "VG-AMX-2604",
            manufacturingDate = dateOffset(-45),
            expiryDate = dateOffset(360),
            physicalQuantity = 220
        ),
        BatchRecord(
            batchId = "B_M101_5",
            skuId = "MFG_101_AMOX_DT",
            ownerUserId = 101,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Amoxicillin 250 mg Dispersible (Tablet)",
            supplierName = "Vanguard API & Generics Pvt. Ltd.",
            batchNumber = "VG-ADT-2605",
            manufacturingDate = dateOffset(-30),
            expiryDate = dateOffset(280),
            physicalQuantity = 160
        ),
        BatchRecord(
            batchId = "B_M101_6",
            skuId = "MFG_101_MET_TAB",
            ownerUserId = 101,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Metformin HCl 500 mg SR (Tablet)",
            supplierName = "Vanguard API & Generics Pvt. Ltd.",
            batchNumber = "VG-MET-2606",
            manufacturingDate = dateOffset(-20),
            expiryDate = dateOffset(480),
            physicalQuantity = 300
        ),
        BatchRecord(
            batchId = "B_M101_7",
            skuId = "MFG_101_ATOR_TAB",
            ownerUserId = 101,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Atorvastatin 20 mg (Tablet)",
            supplierName = "Vanguard API & Generics Pvt. Ltd.",
            batchNumber = "VG-ATR-2607",
            manufacturingDate = dateOffset(-120),
            expiryDate = dateOffset(25),
            physicalQuantity = 45
        ),
        // Manufacturer 102 & 103 batches
        BatchRecord(
            batchId = "B_M102_1",
            skuId = "MFG_102_TAB",
            ownerUserId = 102,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Paracetamol 650 mg (Tablet)",
            supplierName = "Apex Synthesis Laboratories",
            batchNumber = "AX-PAR-901",
            manufacturingDate = dateOffset(-40),
            expiryDate = dateOffset(400),
            physicalQuantity = 260
        ),
        BatchRecord(
            batchId = "B_M102_2",
            skuId = "MFG_102_SYR",
            ownerUserId = 102,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Paracetamol 250 mg/5 ml (Syrup)",
            supplierName = "Apex Synthesis Laboratories",
            batchNumber = "AX-SYR-902",
            manufacturingDate = dateOffset(-50),
            expiryDate = dateOffset(310),
            physicalQuantity = 150
        ),
        BatchRecord(
            batchId = "B_M102_3",
            skuId = "MFG_102_AMOX_CAP",
            ownerUserId = 102,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Amoxicillin 500 mg (Capsule)",
            supplierName = "Apex Synthesis Laboratories",
            batchNumber = "AX-AMX-903",
            manufacturingDate = dateOffset(-25),
            expiryDate = dateOffset(350),
            physicalQuantity = 190
        ),
        BatchRecord(
            batchId = "B_M102_4",
            skuId = "MFG_102_AZI_TAB",
            ownerUserId = 102,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Azithromycin 500 mg (Tablet)",
            supplierName = "Apex Synthesis Laboratories",
            batchNumber = "AX-AZI-904",
            manufacturingDate = dateOffset(-15),
            expiryDate = dateOffset(410),
            physicalQuantity = 210
        ),
        BatchRecord(
            batchId = "B_M103_1",
            skuId = "MFG_103_TAB",
            ownerUserId = 103,
            ownerRole = UserRole.MANUFACTURER,
            productName = "Paracetamol 650 mg (Tablet)",
            supplierName = "Helios ChemPharma Works",
            batchNumber = "HC-PAR-511",
            manufacturingDate = dateOffset(-35),
            expiryDate = dateOffset(320),
            physicalQuantity = 340
        ),
        // Brand 201 & 202 batches (includes near-expiry batch visible in Stockist & Brand alerts)
        BatchRecord(
            batchId = "B_BR101_1",
            skuId = "BR_101",
            ownerUserId = 201,
            ownerRole = UserRole.BRAND,
            productName = "CorePara 650",
            supplierName = "MedCore Formulations Ltd.",
            batchNumber = "MC-CP650-01",
            manufacturingDate = dateOffset(-240),
            expiryDate = dateOffset(21),
            physicalQuantity = 60
        ),
        BatchRecord(
            batchId = "B_BR101_2",
            skuId = "BR_101",
            ownerUserId = 201,
            ownerRole = UserRole.BRAND,
            productName = "CorePara 650",
            supplierName = "MedCore Formulations Ltd.",
            batchNumber = "MC-CP650-02",
            manufacturingDate = dateOffset(-30),
            expiryDate = dateOffset(480),
            physicalQuantity = 240
        ),
        BatchRecord(
            batchId = "B_BR102_1",
            skuId = "BR_102",
            ownerUserId = 202,
            ownerRole = UserRole.BRAND,
            productName = "ZeniMol 650",
            supplierName = "Zenith BioCare Pharma",
            batchNumber = "ZB-ZM650-11",
            manufacturingDate = dateOffset(-45),
            expiryDate = dateOffset(390),
            physicalQuantity = 320
        ),
        BatchRecord(
            batchId = "B_BR103_1",
            skuId = "BR_103",
            ownerUserId = 201,
            ownerRole = UserRole.BRAND,
            productName = "CoreMox 500",
            supplierName = "MedCore Formulations Ltd.",
            batchNumber = "MC-CM500-07",
            manufacturingDate = dateOffset(-180),
            expiryDate = dateOffset(14),
            physicalQuantity = 95
        ),
        BatchRecord(
            batchId = "B_BR104_1",
            skuId = "BR_104",
            ownerUserId = 202,
            ownerRole = UserRole.BRAND,
            productName = "AmoxiZen 500",
            supplierName = "Zenith BioCare Pharma",
            batchNumber = "ZB-AZ500-03",
            manufacturingDate = dateOffset(-25),
            expiryDate = dateOffset(365),
            physicalQuantity = 180
        ),
        BatchRecord(
            batchId = "B_BR105_1",
            skuId = "BR_105",
            ownerUserId = 201,
            ownerRole = UserRole.BRAND,
            productName = "GlycoCore SR 500",
            supplierName = "MedCore Formulations Ltd.",
            batchNumber = "MC-GC500-19",
            manufacturingDate = dateOffset(-60),
            expiryDate = dateOffset(410),
            physicalQuantity = 210
        ),
        BatchRecord(
            batchId = "B_BR106_1",
            skuId = "BR_106",
            ownerUserId = 202,
            ownerRole = UserRole.BRAND,
            productName = "AzithroZen 500",
            supplierName = "Zenith BioCare Pharma",
            batchNumber = "ZB-AZT-22",
            manufacturingDate = dateOffset(-40),
            expiryDate = dateOffset(300),
            physicalQuantity = 140
        )
    )

    val orders: List<OrderRecord> = listOf(
        // 1. PENDING order from Brand 201 -> Manufacturer 101 (reserves 30 units of MFG_101_AMOX_CAP)
        OrderRecord(
            orderId = 5001,
            parentCheckoutId = null,
            buyerId = 201,
            buyerName = "MedCore Formulations Ltd.",
            buyerRole = UserRole.BRAND,
            sellerId = 101,
            sellerName = "Vanguard API & Generics Pvt. Ltd.",
            sellerRole = UserRole.MANUFACTURER,
            items = listOf(
                OrderLineItem(
                    skuId = "MFG_101_AMOX_CAP",
                    productName = "Amoxicillin 500 mg",
                    genericName = "Amoxicillin",
                    dosageForm = "Capsule",
                    strength = "500 mg",
                    quantity = 50,
                    unitPrice = 34.00,
                    labelRequirement = "HDPE Drum + MedCore Batch Tag"
                )
            ),
            totalAmount = 1700.00,
            status = OrderStatus.PENDING,
            createdAt = dateOffset(-1),
            updatedAt = dateOffset(-1),
            deliveryAddress = "Tower B, Corporate Pharma Park, Andheri East, Mumbai 400093",
            requestedDeliveryDate = dateOffset(5),
            estimatedDeliveryDate = null,
            logisticsCost = null,
            statusHistory = listOf(
                OrderStatusEvent(OrderStatus.PENDING, dateOffset(-1), "Submitted by MedCore; 50 units reserved.")
            )
        ),
        // 2. CONFIRMED order from Brand 202 -> Manufacturer 101 (reserves 40 units of MFG_101_MET_TAB)
        OrderRecord(
            orderId = 5002,
            parentCheckoutId = null,
            buyerId = 202,
            buyerName = "Zenith BioCare Pharma",
            buyerRole = UserRole.BRAND,
            sellerId = 101,
            sellerName = "Vanguard API & Generics Pvt. Ltd.",
            sellerRole = UserRole.MANUFACTURER,
            items = listOf(
                OrderLineItem(
                    skuId = "MFG_101_MET_TAB",
                    productName = "Metformin HCl 500 mg SR",
                    genericName = "Metformin Hydrochloride",
                    dosageForm = "Tablet",
                    strength = "500 mg SR",
                    quantity = 60,
                    unitPrice = 15.20,
                    labelRequirement = "Standard Bulk Liner"
                )
            ),
            totalAmount = 912.00,
            status = OrderStatus.CONFIRMED,
            createdAt = dateOffset(-3),
            updatedAt = dateOffset(-2),
            deliveryAddress = "44 Industrial Corridor, Guindy, Chennai 600032",
            requestedDeliveryDate = dateOffset(3),
            estimatedDeliveryDate = dateOffset(2),
            logisticsCost = 450.00,
            statusHistory = listOf(
                OrderStatusEvent(OrderStatus.PENDING, dateOffset(-3), "Order submitted."),
                OrderStatusEvent(OrderStatus.CONFIRMED, dateOffset(-2), "Confirmed by Vanguard; reservation retained.")
            )
        ),
        // 3. DISPATCHED order from Brand 201 -> Manufacturer 102 (reserves 40 units of MFG_102_AZI_TAB)
        OrderRecord(
            orderId = 5003,
            parentCheckoutId = null,
            buyerId = 201,
            buyerName = "MedCore Formulations Ltd.",
            buyerRole = UserRole.BRAND,
            sellerId = 102,
            sellerName = "Apex Synthesis Laboratories",
            sellerRole = UserRole.MANUFACTURER,
            items = listOf(
                OrderLineItem(
                    skuId = "MFG_102_AZI_TAB",
                    productName = "Azithromycin 500 mg",
                    genericName = "Azithromycin",
                    dosageForm = "Tablet",
                    strength = "500 mg",
                    quantity = 40,
                    unitPrice = 48.00,
                    labelRequirement = "Moisture-Barrier Foil Drum"
                )
            ),
            totalAmount = 1920.00,
            status = OrderStatus.DISPATCHED,
            createdAt = dateOffset(-4),
            updatedAt = dateOffset(-1),
            deliveryAddress = "Tower B, Corporate Pharma Park, Andheri East, Mumbai 400093",
            requestedDeliveryDate = dateOffset(1),
            estimatedDeliveryDate = dateOffset(1),
            logisticsCost = 620.00,
            statusHistory = listOf(
                OrderStatusEvent(OrderStatus.PENDING, dateOffset(-4), "Order submitted."),
                OrderStatusEvent(OrderStatus.CONFIRMED, dateOffset(-3), "Confirmed by Apex Synthesis."),
                OrderStatusEvent(OrderStatus.DISPATCHED, dateOffset(-1), "In transit via PharmaCold Freight; reservation retained.")
            )
        ),
        // 4. DELIVERED order (already deducted at seed creation, reservation inactive)
        OrderRecord(
            orderId = 5004,
            parentCheckoutId = null,
            buyerId = 201,
            buyerName = "MedCore Formulations Ltd.",
            buyerRole = UserRole.BRAND,
            sellerId = 101,
            sellerName = "Vanguard API & Generics Pvt. Ltd.",
            sellerRole = UserRole.MANUFACTURER,
            items = listOf(
                OrderLineItem(
                    skuId = "MFG_101_INJ",
                    productName = "Paracetamol 1000 mg/100 ml",
                    genericName = "Paracetamol",
                    dosageForm = "Injection",
                    strength = "1000 mg/100 ml IV Vial",
                    quantity = 25,
                    unitPrice = 64.00
                )
            ),
            totalAmount = 1600.00,
            status = OrderStatus.DELIVERED,
            createdAt = dateOffset(-10),
            updatedAt = dateOffset(-6),
            deliveryAddress = "Tower B, Corporate Pharma Park, Andheri East, Mumbai 400093",
            requestedDeliveryDate = dateOffset(-6),
            estimatedDeliveryDate = dateOffset(-6),
            logisticsCost = 500.00,
            deliveryDeducted = true,
            statusHistory = listOf(
                OrderStatusEvent(OrderStatus.PENDING, dateOffset(-10), "Order submitted."),
                OrderStatusEvent(OrderStatus.CONFIRMED, dateOffset(-9), "Confirmed by Vanguard."),
                OrderStatusEvent(OrderStatus.DISPATCHED, dateOffset(-8), "Dispatched."),
                OrderStatusEvent(OrderStatus.DELIVERED, dateOffset(-6), "Delivered; physical batch stock deducted and reservation released.")
            )
        ),
        // 5. CANCELLED order (no active reservation)
        OrderRecord(
            orderId = 5005,
            parentCheckoutId = null,
            buyerId = 301,
            buyerName = "Metro Medico Distributors",
            buyerRole = UserRole.STOCKIST,
            sellerId = 202,
            sellerName = "Zenith BioCare Pharma",
            sellerRole = UserRole.BRAND,
            items = listOf(
                OrderLineItem(
                    skuId = "BR_102",
                    productName = "ZeniMol 650",
                    genericName = "Paracetamol",
                    dosageForm = "Tablet",
                    strength = "650 mg",
                    quantity = 20,
                    unitPrice = 26.80
                )
            ),
            totalAmount = 536.00,
            status = OrderStatus.CANCELLED,
            createdAt = dateOffset(-7),
            updatedAt = dateOffset(-6),
            deliveryAddress = "Godown 14, Bhagirath Palace, Delhi 110006",
            requestedDeliveryDate = dateOffset(-2),
            estimatedDeliveryDate = null,
            logisticsCost = null,
            rejectionReason = "Buyer revised monthly indent volume",
            statusHistory = listOf(
                OrderStatusEvent(OrderStatus.PENDING, dateOffset(-7), "Order submitted."),
                OrderStatusEvent(OrderStatus.CANCELLED, dateOffset(-6), "Cancelled by Stockist before dispatch; reservation released.")
            )
        ),
        // 6. REJECTED order example (demo status model)
        OrderRecord(
            orderId = 5006,
            parentCheckoutId = null,
            buyerId = 302,
            buyerName = "Central Lifeline Stockists",
            buyerRole = UserRole.STOCKIST,
            sellerId = 201,
            sellerName = "MedCore Formulations Ltd.",
            sellerRole = UserRole.BRAND,
            items = listOf(
                OrderLineItem(
                    skuId = "BR_103",
                    productName = "CoreMox 500",
                    genericName = "Amoxicillin",
                    dosageForm = "Capsule",
                    strength = "500 mg",
                    quantity = 15,
                    unitPrice = 54.00
                )
            ),
            totalAmount = 810.00,
            status = OrderStatus.REJECTED,
            createdAt = dateOffset(-5),
            updatedAt = dateOffset(-4),
            deliveryAddress = "Dawa Bazaar Complex, Shop 88, Indore 452001",
            requestedDeliveryDate = dateOffset(0),
            estimatedDeliveryDate = null,
            logisticsCost = null,
            rejectionReason = "Buyer Form 20B license verification currently rejected",
            statusHistory = listOf(
                OrderStatusEvent(OrderStatus.PENDING, dateOffset(-5), "Order submitted."),
                OrderStatusEvent(OrderStatus.REJECTED, dateOffset(-4), "Rejected by MedCore (Demo status); reservation released.")
            )
        ),
        // 7. PENDING Stockist order from Stockist 301 -> Brand 201 (visible in Stockist Orders & Brand Orders Received)
        OrderRecord(
            orderId = 5007,
            parentCheckoutId = null,
            buyerId = 301,
            buyerName = "Metro Medico Distributors",
            buyerRole = UserRole.STOCKIST,
            sellerId = 201,
            sellerName = "MedCore Formulations Ltd.",
            sellerRole = UserRole.BRAND,
            items = listOf(
                OrderLineItem(
                    skuId = "BR_101",
                    productName = "CorePara 650",
                    genericName = "Paracetamol",
                    dosageForm = "Tablet",
                    strength = "650 mg",
                    quantity = 25,
                    unitPrice = 28.50
                ),
                OrderLineItem(
                    skuId = "BR_105",
                    productName = "GlycoCore SR 500",
                    genericName = "Metformin Hydrochloride",
                    dosageForm = "Tablet",
                    strength = "500 mg",
                    quantity = 20,
                    unitPrice = 24.00
                )
            ),
            totalAmount = 1192.50,
            status = OrderStatus.PENDING,
            createdAt = dateOffset(0),
            updatedAt = dateOffset(0),
            deliveryAddress = "Godown 14, Wholesale Drug Market, Bhagirath Palace, Delhi 110006",
            requestedDeliveryDate = dateOffset(4),
            estimatedDeliveryDate = null,
            logisticsCost = null,
            statusHistory = listOf(
                OrderStatusEvent(OrderStatus.PENDING, dateOffset(0), "Submitted by Metro Medico; stock reserved.")
            )
        ),
        // 8. DISPATCHED Stockist order from Stockist 301 -> Brand 202
        OrderRecord(
            orderId = 5008,
            parentCheckoutId = null,
            buyerId = 301,
            buyerName = "Metro Medico Distributors",
            buyerRole = UserRole.STOCKIST,
            sellerId = 202,
            sellerName = "Zenith BioCare Pharma",
            sellerRole = UserRole.BRAND,
            items = listOf(
                OrderLineItem(
                    skuId = "BR_106",
                    productName = "AzithroZen 500",
                    genericName = "Azithromycin",
                    dosageForm = "Tablet",
                    strength = "500 mg",
                    quantity = 20,
                    unitPrice = 74.00
                )
            ),
            totalAmount = 1480.00,
            status = OrderStatus.DISPATCHED,
            createdAt = dateOffset(-2),
            updatedAt = dateOffset(-1),
            deliveryAddress = "Godown 14, Wholesale Drug Market, Bhagirath Palace, Delhi 110006",
            requestedDeliveryDate = dateOffset(2),
            estimatedDeliveryDate = dateOffset(1),
            logisticsCost = 340.00,
            statusHistory = listOf(
                OrderStatusEvent(OrderStatus.PENDING, dateOffset(-2), "Order submitted."),
                OrderStatusEvent(OrderStatus.CONFIRMED, dateOffset(-2), "Confirmed by Zenith BioCare."),
                OrderStatusEvent(OrderStatus.DISPATCHED, dateOffset(-1), "Dispatched to Delhi godown; reservation retained.")
            )
        )
    )

    val reservations: List<StockReservation> = listOf(
        StockReservation("RES-5001-0", 5001, "MFG_101_AMOX_CAP", 50, active = true),
        StockReservation("RES-5002-0", 5002, "MFG_101_MET_TAB", 60, active = true),
        StockReservation("RES-5003-0", 5003, "MFG_102_AZI_TAB", 40, active = true),
        StockReservation("RES-5004-0", 5004, "MFG_101_INJ", 25, active = false),
        StockReservation("RES-5005-0", 5005, "BR_102", 20, active = false),
        StockReservation("RES-5006-0", 5006, "BR_103", 15, active = false),
        StockReservation("RES-5007-0", 5007, "BR_101", 25, active = true),
        StockReservation("RES-5007-1", 5007, "BR_105", 20, active = true),
        StockReservation("RES-5008-0", 5008, "BR_106", 20, active = true)
    )

    val documentSubmissions: List<DocumentSubmission> = listOf(
        DocumentSubmission(
            id = "DOC-901",
            userId = 103,
            companyName = "Helios ChemPharma Works",
            userRole = UserRole.MANUFACTURER,
            documentType = "Form 25 Manufacturing License & WHO-GMP",
            licenseNumber = "GJ-MFG-2025-1190",
            attachmentName = "helios_mfg_license.pdf",
            submittedAt = dateOffset(-2),
            status = VerificationStatus.PENDING
        ),
        DocumentSubmission(
            id = "DOC-902",
            userId = 104,
            companyName = "NovaGenix Pilot Unit (New Account)",
            userRole = UserRole.MANUFACTURER,
            documentType = "State FDA Manufacturing Application",
            licenseNumber = "HP-MFG-2026-0042",
            attachmentName = "novagenix_application.pdf",
            submittedAt = dateOffset(-1),
            status = VerificationStatus.PENDING
        ),
        DocumentSubmission(
            id = "DOC-903",
            userId = 201,
            companyName = "MedCore Formulations Ltd.",
            userRole = UserRole.BRAND,
            documentType = "Form 20B / 21B & Trademark Certificate",
            licenseNumber = "MH-BRD-2024-5521",
            attachmentName = "medcore_wholesale_20B.pdf",
            submittedAt = dateOffset(-14),
            status = VerificationStatus.APPROVED,
            reviewerComment = "Demo sample verified against State Registry."
        ),
        DocumentSubmission(
            id = "DOC-904",
            userId = 302,
            companyName = "Central Lifeline Stockists",
            userRole = UserRole.STOCKIST,
            documentType = "Wholesale Drug License Form 20B",
            licenseNumber = "MP-STK-20B-1192",
            attachmentName = "lifeline_license.pdf",
            submittedAt = dateOffset(-6),
            status = VerificationStatus.REJECTED,
            reviewerComment = "Uploaded scan expired; renewal copy requested."
        )
    )

    val complaints: List<ComplaintTicket> = listOf(
        ComplaintTicket(
            id = "CMP-301",
            submittedByUserId = 301,
            submittedByName = "Metro Medico Distributors",
            submittedByRole = UserRole.STOCKIST,
            relatedOrderId = 5008,
            category = "Transit Temperature / Packaging",
            subject = "Outer carton dampness noticed on partial consignment",
            description = "2 out of 20 master cartons arrived with minor moisture marks on outer wrap. Inner blister strips intact.",
            evidenceSummary = "Photo log: carton_seal_5008.jpg (Demo attachment placeholder)",
            createdAt = dateOffset(-1),
            priority = ComplaintPriority.HIGH,
            status = ComplaintStatus.OPEN,
            internalNotes = listOf("Awaiting Zenith BioCare dispatch manifest verification.")
        ),
        ComplaintTicket(
            id = "CMP-302",
            submittedByUserId = 201,
            submittedByName = "MedCore Formulations Ltd.",
            submittedByRole = UserRole.BRAND,
            relatedOrderId = 5003,
            category = "Certificate of Analysis (CoA)",
            subject = "Missing signed CoA sheet in digital packet",
            description = "Batch AX-AZI-904 dispatched without digital CoA attachment in the shipment notice.",
            evidenceSummary = "Dispatch Challan #CH-5003",
            createdAt = dateOffset(-2),
            priority = ComplaintPriority.MEDIUM,
            status = ComplaintStatus.UNDER_REVIEW,
            internalNotes = listOf("Assigned to QA Compliance Desk.")
        ),
        ComplaintTicket(
            id = "CMP-303",
            submittedByUserId = 101,
            submittedByName = "Vanguard API & Generics Pvt. Ltd.",
            submittedByRole = UserRole.MANUFACTURER,
            relatedOrderId = 5004,
            category = "Billing & Tax Invoice",
            subject = "GST HSN code clarification resolved for IV vials",
            description = "HSN 3004 reconciliation completed with buyer accounts team.",
            evidenceSummary = "Credit note #CN-108",
            createdAt = dateOffset(-5),
            priority = ComplaintPriority.LOW,
            status = ComplaintStatus.RESOLVED,
            internalNotes = listOf("Verified GSTN schedule."),
            resolutionReason = "Revised e-invoice issued and accepted by MedCore."
        )
    )

    val adminActivityLogs: List<AdminActivityLog> = listOf(
        AdminActivityLog("LOG-1", dateOffset(-1), "Flagged CMP-301 for cold-chain packaging review."),
        AdminActivityLog("LOG-2", dateOffset(-4), "Rejected DOC-904 (Central Lifeline Stockists) — expired Form 20B."),
        AdminActivityLog("LOG-3", dateOffset(-5), "Resolved CMP-303 after invoice reconciliation.")
    )
}
