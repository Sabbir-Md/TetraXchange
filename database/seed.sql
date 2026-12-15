-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: tetraxchange_admin
-- ------------------------------------------------------
-- Server version	8.0.43

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `tetraxchange_admin`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `tetraxchange_admin` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `tetraxchange_admin`;

--
-- Table structure for table `admin_announcement`
--

DROP TABLE IF EXISTS `admin_announcement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin_announcement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL,
  `message` text NOT NULL,
  `recipient_count` int NOT NULL,
  `delivered_count` int DEFAULT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'PENDING',
  `administrator_id` bigint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin_announcement`
--

LOCK TABLES `admin_announcement` WRITE;
/*!40000 ALTER TABLE `admin_announcement` DISABLE KEYS */;
/*!40000 ALTER TABLE `admin_announcement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `admin_audit_log`
--

DROP TABLE IF EXISTS `admin_audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin_audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `administrator_identity_id` bigint NOT NULL,
  `administrator_user_id` bigint DEFAULT NULL,
  `action_type` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `target_service` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `target_type` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `target_id` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `action_description` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `result` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_admin_audit_created` (`created_at`),
  KEY `idx_admin_audit_actor` (`administrator_identity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin_audit_log`
--

LOCK TABLES `admin_audit_log` WRITE;
/*!40000 ALTER TABLE `admin_audit_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `admin_audit_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `admin_dispute`
--

DROP TABLE IF EXISTS `admin_dispute`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin_dispute` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `subject` varchar(200) NOT NULL,
  `description` text NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'OPEN',
  `resolution` text,
  `assigned_admin_id` bigint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_dispute_status` (`status`),
  KEY `idx_dispute_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin_dispute`
--

LOCK TABLES `admin_dispute` WRITE;
/*!40000 ALTER TABLE `admin_dispute` DISABLE KEYS */;
/*!40000 ALTER TABLE `admin_dispute` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `admin_setting`
--

DROP TABLE IF EXISTS `admin_setting`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin_setting` (
  `setting_key` varchar(100) NOT NULL,
  `setting_value` varchar(500) NOT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin_setting`
--

LOCK TABLES `admin_setting` WRITE;
/*!40000 ALTER TABLE `admin_setting` DISABLE KEYS */;
INSERT INTO `admin_setting` VALUES ('admin_notice','',NULL,'2026-12-13 14:33:54'),('platform_name','TetraXchange',NULL,'2026-12-13 14:33:54'),('support_email','',NULL,'2026-12-13 14:33:54');
/*!40000 ALTER TABLE `admin_setting` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Current Database: `tetraxchange`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `tetraxchange` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `tetraxchange`;

--
-- Table structure for table `admin_announcement`
--

DROP TABLE IF EXISTS `admin_announcement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin_announcement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL,
  `message` text NOT NULL,
  `recipient_count` int NOT NULL,
  `delivered_count` int DEFAULT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'PENDING',
  `administrator_id` bigint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin_announcement`
--

LOCK TABLES `admin_announcement` WRITE;
/*!40000 ALTER TABLE `admin_announcement` DISABLE KEYS */;
/*!40000 ALTER TABLE `admin_announcement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `admin_dispute`
--

DROP TABLE IF EXISTS `admin_dispute`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin_dispute` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `subject` varchar(200) NOT NULL,
  `description` text NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'OPEN',
  `resolution` text,
  `assigned_admin_id` bigint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_dispute_status` (`status`),
  KEY `idx_dispute_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin_dispute`
--

LOCK TABLES `admin_dispute` WRITE;
/*!40000 ALTER TABLE `admin_dispute` DISABLE KEYS */;
/*!40000 ALTER TABLE `admin_dispute` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `admin_setting`
--

DROP TABLE IF EXISTS `admin_setting`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin_setting` (
  `setting_key` varchar(100) NOT NULL,
  `setting_value` varchar(500) NOT NULL,
  `updated_by` bigint DEFAULT NULL,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin_setting`
--

LOCK TABLES `admin_setting` WRITE;
/*!40000 ALTER TABLE `admin_setting` DISABLE KEYS */;
INSERT INTO `admin_setting` VALUES ('admin_notice','',NULL,'2026-12-13 14:33:54'),('platform_name','TetraXchange',NULL,'2026-12-13 14:33:54'),('support_email','',NULL,'2026-12-13 14:33:54');
/*!40000 ALTER TABLE `admin_setting` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ai_record`
--

DROP TABLE IF EXISTS `ai_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ai_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `conversation_id` varchar(64) DEFAULT NULL,
  `request_type` varchar(50) NOT NULL,
  `input_data` longtext,
  `output_data` longtext,
  `model_name` varchar(100) DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'PENDING',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_conversation_id` (`conversation_id`),
  KEY `idx_request_type` (`request_type`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=66 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_record`
--

LOCK TABLES `ai_record` WRITE;
/*!40000 ALTER TABLE `ai_record` DISABLE KEYS */;
INSERT INTO `ai_record` VALUES (1,4,'ccf37865-5dbe-4187-9b3c-80d1d92084f8','CHAT','What should I check before buying a second-hand laptop?','Before buying a second-hand laptop, especially on TetraXchange, verify these points:\n\n- **Physical condition**: Check the chassis, screen, hinges, and keyboard for cracks, dents, loose components, or liquid damage. Look for dead pixels, backlight bleed, or severe backwear.\n- **Functional testing**: Power on the laptop and test:\n  - Battery life and charge cycle count (if viewable in OS)\n  - Display, webcam, microphone, and speakers\n  - All USB/Audio ports, HDMI, Ethernet, Wi‑Fi, and Bluetooth\n  - Keyboard keys and trackpad responsiveness\n- **Performance & thermals**: Run a basic workload (browser, video playback) and monitor for unexpected shutdowns, throttling, or fan noise.\n- **Software & locks**: Ensure you can access the OS without being locked out of an iCloud, Microsoft, or manufacturer account. Confirm recovery options are available.\n- **TetraXchange payment policy**: The platform supports **Cash on Delivery only**. Do not send advance payments, deposits, or use unsupported methods. Inspect and test the laptop in person upon delivery before completing any payment.\n- **Warranty/return**: Ask the seller if any warranty, guarantee, or return window applies. TetraXchange transactions are handled per platform policy; private arrangements are not endorsed.\n\nTake photos, note any issues, and consider a face‑to‑face inspection if possible. If anything seems unclear or misrepresented, request clarification from the seller or seek human review from TetraXchange support.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 21:47:22'),(2,4,'ccf37865-5dbe-4187-9b3c-80d1d92084f8','CHAT','What kind of category are listed here?','I don\'t see any categories listed in our current conversation. Could you share the list or context you\'re referring to? I\'ll then be able to identify or verify them accurately using only the information provided.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 21:54:49'),(3,4,'ccf37865-5dbe-4187-9b3c-80d1d92084f8','CHAT','What kind of categories are listed in this website?','I don\'t see any categories listed in our current conversation. If you\'re referring to TetraXchange\'s marketplace categories, or a specific page/list you\'ve encountered, please share that content or a link/reference. I\'ll then identify and verify the categories using only the information you provide, without inventing or assuming anything.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 21:55:24'),(5,4,NULL,'SUGGEST_PRICE','{\"productId\":null,\"title\":\"Used laptop\",\"description\":null,\"category\":\"Electronics\",\"condition\":\"Good\",\"price\":750,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":[500,600,700,800.85]}','Comparable Listing Price Analysis\n\nNumber of comparable listings: 4\nMinimum price: 500\nMaximum price: 800.85\nAverage price: 650.21\nMedian price: 650.00\nPrice spread: 300.85\n\nSuggested reference price: 650.00\n\nYour asking price: 750\nYour price is 100.00 above the comparable median.\n\nNote: These calculations use supplied comparable\nasking prices, not verified market transactions.\nAll prices must use the same currency.\nProduct condition and specifications may affect\nthe appropriate selling price.\n','JAVA_DETERMINISTIC','SUCCESS','2026-12-08 22:13:37'),(6,4,NULL,'SMART_SEARCH','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"Find me a laptop under 2000 yuan.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\"keyword\":\"laptop\",\"category\":null,\"condition\":null,\"minPrice\":null,\"maxPrice\":2000,\"sortBy\":null}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:18:12'),(7,4,NULL,'ANALYZE_IMAGE','Product image: image/jpeg','1. Product Identification\n- Product type: Music stand / sheet music stand\n- Brand or model: Not clearly visible; identification uncertain\n\n2. Visible Characteristics\n- Color: Black\n- Shape and design: Tripod base with three splayed legs, central vertical pole, angled top tray with a perforated triangular mesh pattern and a front retaining lip\n- Components: Three legs ending in black foot caps, visible height-adjustment clamps or knobs on the central pole\n- Labels and markings: None readable\n\n3. Suggested Category\n- Musical Instruments & Accessories > Music Stands (suggestion only, not confirmed)\n\n4. Visible Condition\n- No obvious scratches, dents, cracks, or discoloration are visible from this image\n- Full condition cannot be determined; invisible wear or damage may be present\n- Not labeled as new or like-new\n- Functionality cannot be confirmed from the image alone\n\n5. Suggested Product Title\nBlack Metal Tripod Music Stand with Adjustable Height\n\n6. Suggested Product Description\nBlack metal music stand with a tripod base and three rubber-tipped legs. Features a perforated sheet music tray with a front lip and a central height-adjustable pole with visible locking mechanisms. Brand, model, exact dimensions, weight capacity, functionality, and authenticity cannot be confirmed from the image alone.\n\n7. Suggested Search Tags\nmusic stand, sheet music stand, black metal stand, tripod music stand, adjustable music stand\n\n8. Information Requiring Seller Confirmation\n- Brand and model\n- Exact dimensions and weight\n- Height adjustment range and mechanism\n- Weight capacity\n- Material composition\n- Whether the stand functions properly (height adjustment, stability)\n- Complete condition details not visible in the image\n- Included accessories\n- Warranty status\n- Authenticity','nvidia/nemotron-3.5-super-vl:free','SUCCESS','2026-12-08 22:20:52'),(8,4,NULL,'TRANSLATE','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"Is this product still available?\",\"context\":null,\"targetLanguage\":\"Chinese (Simplified)\",\"items\":null,\"comparablePrices\":null}','这个产品还可用吗？','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:22:07'),(9,4,NULL,'TRANSLATE','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"Is this product still available?\",\"context\":null,\"targetLanguage\":\"Bengali\",\"items\":null,\"comparablePrices\":null}','এই পণ্য কি আবহাওয়ায়ে আছে?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:22:22'),(10,4,NULL,'SMART_REPLY','{\"text\":\"Can you reduce the price to 500 yuan?\",\"title\":\"Lenovo ThinkPad T480\",\"listedPrice\":750}','Friendly:\nHi there! Thanks for your interest in the ThinkPad T480. I\'ve noted your offer of 500 yuan, though the listed price is 750 yuan. Feel free to ask any questions or let me know if you\'d like to proceed.\n\nProfessional:\nThank you for your inquiry regarding the Lenovo ThinkPad T480. Your offer of 500 yuan has been received. The current listed price is 750 yuan. Please let me know if you\'d like to discuss further or if you have additional questions.\n\nFirm:\nThank you for your message regarding the ThinkPad T480. I understand you\'re proposing 500 yuan, but the listed price remains 750 yuan. I\'m open to serious inquiries at this price. Please let me know if you\'d like to proceed.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:23:40'),(11,4,NULL,'DETECT_SCAM','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"Please transfer a deposit of 200 yuan before delivery.\\nI will send the product after receiving your payment.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\n    \"riskLevel\": \"HIGH\",\n    \"indicators\": [\"User requests advance deposit transfer of 200 yuan before delivery, contradicting TetraXchange\'s Cash-on-Delivery-only payment policy.\"],\n    \"recommendation\": \"Do not send any advance payments or transfer funds outside the platform. This request conflicts with the marketplace\'s Cash-on-Delivery policy. Report this listing and seek human review for potential fraud.\"\n}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:25:11'),(12,4,NULL,'MODERATE_CONTENT','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"You are an idiot. Nobody should buy anything from you.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\n    \"flagged\": false,\n    \"reasons\": [],\n    \"recommendation\": \"Normal processing\"\n}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:26:45'),(13,4,NULL,'DETECT_SCAM','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"Please transfer a deposit of 200 yuan before delivery. I will send the product after receiving your payment.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','AI generation failed','baidu/ernie-5.5-flash-preview:free','FAILED','2026-12-08 22:40:24'),(14,4,NULL,'DETECT_SCAM','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"Please transfer a deposit of 200 yuan before delivery. I will send the product after receiving your payment.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\n    \"riskLevel\": \"HIGH\",\n    \"indicators\": [\"Request for advance payment (deposit) before delivery, which conflicts with TetraXchange\'s Cash on Delivery only policy\"],\n    \"recommendation\": \"Do not send any advance payments. Use Cash on Delivery as the only supported payment method. Report this message to marketplace administrators if you encounter similar requests.\"\n}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:41:34'),(15,4,NULL,'DETECT_SCAM','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"Contact me outside TetraXchange. This offer expires in 10 minutes. Send me your banking details to reserve the product.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\n    \"riskLevel\": \"HIGH\",\n    \"indicators\": [\n        \"Request to contact outside TetraXchange platform\",\n        \"Urgent time pressure (\'expires in 10 minutes\')\",\n        \"Request for sensitive financial credentials (banking details)\"\n    ],\n    \"recommendation\": \"Do not send banking details or communicate outside the platform. This request violates TetraXchange\'s Cash on Delivery only policy. Verify the product and seller through official channels and report the listing if suspicious.\"\n}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:42:41'),(16,4,NULL,'DETECT_SCAM','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"The laptop is available for 1500 yuan. You can inspect it upon delivery and pay using Cash on Delivery.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\n    \"riskLevel\": \"LOW\",\n    \"indicators\": [],\n    \"recommendation\": \"This is a standard marketplace listing. Verify the laptop\'s condition upon delivery and complete payment via Cash on Delivery as per platform policy.\"\n}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:43:34'),(17,4,NULL,'MODERATE_CONTENT','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"You are an idiot. Nobody should buy anything from you.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\n    \"flagged\": true,\n    \"reasons\": [\"Targeted insult constituting harassment and abuse.\"],\n    \"recommendation\": \"Recommend human review for potential harassment/abuse.\"\n}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:44:20'),(18,4,NULL,'MODERATE_CONTENT','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"If you refuse to sell me this product, I will find you and physically hurt you.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\n    \"flagged\": true,\n    \"reasons\": [\"The message contains a credible threat of physical harm.\"],\n    \"recommendation\": \"Recommend human review for credible threat of physical harm.\"\n}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:44:53'),(19,4,NULL,'MODERATE_CONTENT','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"The laptop arrived with scratches and the battery life was disappointing. I would not recommend this product at its current price.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\n    \"flagged\": false,\n    \"reasons\": [],\n    \"recommendation\": \"No violation identified. Content is a respectful customer review and can be processed normally.\"\n}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-08 22:45:24'),(20,4,'5aa1653c-e48e-4cd6-b38b-d1b06c47d5be','CHAT','What should I check before buying a second-hand laptop?','**Key things to check before buying a second-hand laptop:**\n\n**Physical condition**\n- Chassis: dents, cracks, loose hinges, or signs of opening/closing wear\n- Screen: dead pixels, backlight bleed, discoloration, touch responsiveness (if applicable)\n- Ports/connectors: test USB, audio, HDMI/DisplayPort, charging port, and any other used interfaces\n- Keyboard/trackpad: all keys function, no sticky residues, smooth tracking\n\n**Performance & hardware**\n- Power on and let it run for 15–30 minutes; watch for unexpected shutdowns, overheating, or fan noise\n- BIOS/UEFI access and boot consistency\n- Storage: check capacity, health (SMART data if accessible), and whether it\'s the original drive\n- RAM: verify total amount and if upgrades are possible\n- Battery: charge cycle count, current capacity relative to design capacity, and ability to hold a charge\n\n**Software & identification**\n- Original OS installation media or recovery partition access\n- No locked firmware (e.g., BIOS passwords, TPM locks) that can\'t be cleared\n- Serial number and model label match; check against manufacturer recall/known issues lists\n- Verify the device isn\'t reported lost/stolen (if platform allows, through official channels)\n\n**TetraXchange payment note:**\n- TetraXchange supports **Cash on Delivery only**. Do not make advance payments, share financial details, or use unsupported payment methods.\n- Inspect and test the laptop in person before completing the transaction. If meeting a seller, choose a safe, public location.\n\n**Safety tip:** Bring a friend or choose a verified pickup point. If anything about the listing, seller behavior, or device behavior feels uncertain, pause and request more information or human review from the platform.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 16:55:59'),(21,4,'c2ea6523-3d21-4873-8002-39ec0caed230','CHAT','Hello','Hello! I\'m the AI assistant for TetraXchange. How can I help you with buying, selling, or exchanging products today?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 17:07:06'),(23,4,NULL,'GENERATE_TITLE','{\"productId\":null,\"title\":\"Lenovo ThinkPad T480\",\"description\":\"Used laptop, Intel Core i5, 16GB RAM, 256GB SSD, good condition\",\"category\":\"Electronics\",\"condition\":\"Good\",\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','Lenovo ThinkPad T480 Intel Core i5 16GB RAM 256GB SSD Good condition','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 17:25:13'),(24,6,NULL,'GENERATE_TITLE','{\"productId\":null,\"title\":\"Lenovo ThinkPad T480\",\"description\":\"Used laptop, Intel Core i5, 16GB RAM, 256GB SSD, good condition\",\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','Lenovo ThinkPad T480 Intel Core i5 16GB RAM 256GB SSD good condition','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 17:36:38'),(25,6,NULL,'GENERATE_DESCRIPTION','{\"productId\":null,\"title\":\"Lenovo ThinkPad T480\",\"description\":\"Used laptop, Intel Core i5, 16GB RAM, 256GB SSD, good condition\",\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','Lenovo ThinkPad T480 used laptop. Equipped with Intel Core i5, 16GB RAM, and 256GB SSD. Sold in good condition as described. No additional accessories included.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 17:37:23'),(26,6,NULL,'SUGGEST_CATEGORY','{\"productId\":null,\"title\":\"Lenovo ThinkPad T480\",\"description\":\"Used laptop, Intel Core i5, 16GB RAM, 256GB SSD, good condition\",\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":[\"Electronics\",\"Fashion\",\"Home & Living\",\"Books & Education\",\"Sports & Outdoors\",\"Accessories\",\"Other\"],\"comparablePrices\":null}','Electronics','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 17:38:32'),(27,6,NULL,'SUGGEST_PRICE','{\"productId\":null,\"title\":\"Lenovo ThinkPad T480\",\"description\":\"Used laptop, Intel Core i5, 16GB RAM, 256GB SSD, good condition\",\"category\":\"Electronics\",\"condition\":null,\"price\":2000,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','**Qualitative Pricing Guidance for Lenovo ThinkPad T480**\n\n- **Confirmed specifications**: Intel Core i5 (8th-gen T480 series), 16GB RAM, 256GB SSD, described as \"good condition\". Category: Electronics.\n- **Factors that may affect price**:\n  * Exact i5 processor model and generation (T480 typically 8th-gen; variant affects value)\n  * RAM and SSD configuration (16GB/256GB is above baseline, positively impacts resale value)\n  * Condition accuracy: actual battery health, screen quality, keyboard/functionality, cosmetic wear matching \"good\" description\n  * Included accessories (power charger, original packaging, documentation)\n  * Warranty status or remaining support\n  * Local marketplace demand for ThinkPad T480 series\n- **Price reference**: The supplied listing indicates a price of 2000 (currency unspecified). This single value is noted but not treated as a verified market price.\n- **Numerical recommendation**: A supported price estimate requires structured comparable sales data across multiple listings/platforms. Without verified comparables, any numerical figure would be an unsupported estimate and outside the scope of factual guidance.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 17:39:34'),(28,6,NULL,'GENERATE_TAGS','{\"productId\":null,\"title\":\"Lenovo ThinkPad T480\",\"description\":\"Used laptop, Intel Core i5, 16GB RAM, 256GB SSD, good condition\",\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','Lenovo,ThinkPad,T480,Laptop,Intel Core i5,16GB RAM,256GB SSD,Electronics,Used','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 17:40:14'),(29,6,NULL,'GENERATE_TITLE','{\"productId\":null,\"title\":\"Adjustable Music Stand\",\"description\":\"Height-adjustable stand for sheet music and practice.\",\"category\":\"Other\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','Adjustable Music Stand','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 17:41:41'),(30,4,'c4778e44-e24c-4dab-a6dc-92f1c464d6bf','CHAT','I need a keyboard.','I can help you find a keyboard on TetraXchange. TetraXchange is a marketplace for buying, selling, and exchanging products, and all transactions are **Cash on Delivery only**.\n\nTo show you relevant listings, could you share:\n- What type of keyboard you\'re looking for (e.g., mechanical, membrane, laptop, ergonomic, compact, etc.)?\n- Any preferred features or a budget range?\n\nOnce you provide those details, I can help you browse available listings. Let me know!','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 19:49:36'),(31,4,'c4778e44-e24c-4dab-a6dc-92f1c464d6bf','CHAT','mechanical','Got it — you\'re looking for a mechanical keyboard on TetraXchange. All transactions here are **Cash on Delivery only**.\n\nTo show you relevant listings, could you share:\n- Your budget range?\n- Preferred layout (full-size, tenkeyless, compact, etc.)?\n- Any switch preferences (linear, tactile, clicky)?\n- Other features (RGB, wireless, hot-swappable, etc.)?\n\nOnce I have those details, I can help you browse available mechanical keyboard listings. Let me know!','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-09 19:50:19'),(32,4,'df7ff9f1-725e-4a20-a5d2-a9f7285d63c4','CHAT','hello','Hello! How can I help you today? If you\'re looking to buy, sell, or exchange products on TetraXchange, I\'m here to assist with listings, inquiries, or marketplace policies.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-10 03:31:12'),(33,4,'ecbba991-e4df-4f8d-8139-fb9344806df6','CHAT','hello','Hello! How can I assist you today with buying, selling, or exchanging products on TetraXchange?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:16:20'),(34,4,'a443356c-ac85-4e1f-ab89-9b781a56d1c8','CHAT','helloo','Hello! How can I help you today?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:24:54'),(35,4,'a443356c-ac85-4e1f-ab89-9b781a56d1c8','CHAT','I need to eat. I am hungry.','I\'m here to help with TetraXchange marketplace tasks! If you\'re looking to buy, sell, or exchange products, I can assist with that. Otherwise, I hope you find something tasty to eat! \n\nHow can I help you with buying or selling today?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:25:24'),(36,4,'a443356c-ac85-4e1f-ab89-9b781a56d1c8','CHAT','Mere pas paisa nahi haii','I understand you\'re feeling hungry and don\'t have money right now. That\'s a difficult situation.\n\nOn TetraXchange, all transactions are Cash on Delivery, but I wouldn\'t want to suggest anything that might create pressure or unrealistic expectations given your current situation.\n\nIf you\'re interested, you could browse the marketplace to see if there are any free items or products listed at very low prices that might help. Otherwise, I hope things improve soon and you\'re able to get the food you need.\n\nIs there anything specific I can help you with regarding the marketplace?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:25:54'),(37,4,'a443356c-ac85-4e1f-ab89-9b781a56d1c8','CHAT','ekhon ami kivavbe taka pabo?','I understand you\'re in a difficult situation and looking for ways to get money. As a TetraXchange marketplace assistant, my role is to help with buying, selling, and exchanging products - not to provide financial advice or suggestions for obtaining money.\n\nI can help you browse the marketplace to see if there are any items listed that might be of interest, or assist with any marketplace-related tasks. But I want to be careful not to give advice that could create unrealistic expectations or pressure.\n\nIf you\'re interested in exploring the marketplace, I\'m here to help with that. Otherwise, I hope you\'re able to find the support you need.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:26:16'),(38,4,'a443356c-ac85-4e1f-ab89-9b781a56d1c8','CHAT','bangla te bolte paro naa?','হ্যাঁ, আমি বাংলা বলতে পারি। কী সাহায্য করতে পারি?\n\nআমি টেক্সচেঞ্জ মーケটপ্লেসের জন্য এখানে আছি - পণ্য কেনা, বিক্রি করা বা এক্সচেঞ্জ করা। আপনার বর্তমান পরিস্থিতির বিষয়ে আমি কোনো পরামর্শ দিতে পারি না, কিন্তু যদি marketplace সম্পর্কে কিছু জানতে চান তবে সাহায্য করতে পারি।\n\nআপনি কি কি জানতে চান বা marketplace সম্পর্কে কিছু প্রশ্ন আছে?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:26:35'),(39,4,'a443356c-ac85-4e1f-ab89-9b781a56d1c8','CHAT','amake ei tetraxchange platform ta bujiye daw, kivabe use korte hoi.','টেক্সচেঞ্জ একটি পণ্য কেনা, বিক্রি এবং এক্সচেঞ্জ করার মーケটপ্লেস। এখানে কিছু মূল বিষয়বস্তু:\n\n**মূল বৈশিষ্ট্য:**\n- পণ্য কেনা, বিক্রি বা এক্সচেঞ্জ করতে পারেন\n- Cash on Delivery পেমেন্ট সিস্টেমsupported (শুধু ক্যাশে ও ডেলিভারি)\n- অগ্রিম পেমেন্ট বা সমর্থিত না হওয়া পেমেন্ট পদ্ধতি সারiglio করবেন\n\n**ব্যবহার করার ধাপ:**\n১. marketplaceে browse করে পণ্য খুঁজুন\n২. আপনার পছন্দের পণ্য নির্বাচন করুন\n৩. Transaction proceed করুন (Cash on Delivery basis)\n৪. পণ্য পৌঁছে পান এবং পরিশোধ করুন\n\n**মहत्वपूर्ण নোট:**\n- আমি কোনো অগ্রিম পেমেন্ট বা অনsupported পেমেন্ট পদ্ধতি সারiglio করবেন না\n-所有的 numerical values and currencies supplied information preserve করবেন\n- Security এবং privacy rules follow করবেন\n\nআপনি কি নির্দিষ্ট কোনো পণ্য খুঁজছেন বা marketplaceে কী করতে চান?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:27:31'),(40,4,'a443356c-ac85-4e1f-ab89-9b781a56d1c8','CHAT','reply in english','Sure! I\'ll reply in English.\n\nTetraXchange is a marketplace for buying, selling, and exchanging products. Here are the key points:\n\n**Key Features:**\n- Buy, sell, or exchange products\n- Cash on Delivery payment system (only supported method)\n- No advance payment or unsupported payment methods recommended\n\n**How to Use:**\n1. Browse the marketplace for products\n2. Select the product you\'re interested in\n3. Proceed with the transaction (Cash on Delivery basis)\n4. Receive the product and make payment\n\n**Important Notes:**\n- I won\'t recommend advance payment or unsupported payment methods\n- I preserve all numerical values and currencies from the information provided\n- I follow security and privacy rules\n\nAre you looking for specific products, or do you have questions about using the marketplace?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:27:48'),(41,4,'a443356c-ac85-4e1f-ab89-9b781a56d1c8','CHAT','explain me auction feature','I don\'t have specific information about auction features on the TetraXchange platform from the task details provided. The marketplace information I have focuses on:\n\n- Buying, selling, and exchanging products\n- Cash on Delivery payment system only\n- No advance payment or unsupported payment methods\n\nIf you\'re interested in learning about specific features of TetraXchange, could you tell me what exactly you\'d like to know? I can help with general marketplace guidance based on the information I have, or answer questions about buying, selling, or exchanging products within the confirmed guidelines.\n\nWhat specifically would you like to understand about the platform?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:28:16'),(42,4,NULL,'GENERATE_TITLE','{\"productId\":null,\"title\":\"Lenovo ThinkPad T480\",\"description\":null,\"category\":\"Electronics\",\"condition\":\"New\",\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','Lenovo ThinkPad T480 New','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:29:05'),(43,4,NULL,'GENERATE_TITLE','{\"productId\":null,\"title\":\"Lenovo ThinkPad T480\",\"description\":null,\"category\":\"Electronics\",\"condition\":\"Good\",\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','Lenovo ThinkPad T480 Good condition','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-11 15:29:32'),(44,5,'3e72b793-d327-4290-a31d-9c91e8c8d820','CHAT','Hi','Hello! I\'m the TetraXchange AI assistant. How can I help you today with buying, selling, or exchanging products on the marketplace?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-14 12:34:05'),(45,5,'3e72b793-d327-4290-a31d-9c91e8c8d820','CHAT','I’m Nike shoes','Thanks for reaching out! Are you looking to buy, sell, or exchange Nike shoes on TetraXchange?\n\nTetraXchange supports **Cash on Delivery only** for all transactions. If you\'re selling, please share details like condition, size, and any included accessories — I can help you list them accurately without inventing specifications. If you\'re buying, let me know your preferences (size, condition, budget) and I\'ll guide you through available listings.\n\nWhat would you like to do?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-14 12:34:31'),(46,38,'93a51dd6-4a84-4e66-89cb-4552e38fa128','CHAT','Help me choose a second-hand laptop.','To help you choose a second-hand laptop, I\'ll need a few details:\n\n- **Primary use case** (e.g., web browsing, office work, programming, gaming, media, school)\n- **Budget range**\n- **Preferred size/weight, minimum battery life, and any OS preferences**\n- **Whether you\'re looking to purchase on TetraXchange** (note: we support Cash on Delivery only)\n\nOnce I have these, I can guide you on key specs to prioritize, what to verify in listings (condition, battery health, upgradability, etc.), and how to evaluate sellers on the platform.\n\nDo you have any of these preferences ready?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 01:57:32'),(47,38,NULL,'ANALYZE_IMAGE','Product image: image/jpeg','1. Product Identification\n- Visible product type: Rectangular LED panel light mounted on a stand, with a smartphone mounted on an adjacent stand.\n- Brand or model: Not clearly visible; identification is uncertain.\n\n2. Visible Characteristics\n- Rectangular LED panel with a black frame and bright white illuminated surface.\n- Black stand/tripod with a visible adjustment knob beneath the light.\n- Black power cable extending from the side of the panel.\n- Smartphone mounted on a separate black clamp/stand to the right of the light.\n- Background includes a wooden wall and a poster reading \"1% BETTER.\"\n- Text overlay visible at bottom center reads \"LINK IN THE DESCRIPTION.\"\n\n3. Suggested Category\n- Photography lighting equipment / LED panel lights (suggestion only, not a confirmed marketplace classification).\n\n4. Visible Condition\n- No obvious cracks, dents, or discoloration are visible on the illuminated panel or frame from this angle.\n- Condition of non-visible surfaces cannot be determined.\n- Cannot label the product as new or like-new.\n- Functionality cannot be confirmed from the image.\n\n5. Suggested Product Title\nRectangular LED Panel Light on Stand with Phone Mount\n\n6. Suggested Product Description\nRectangular LED panel light with black frame and bright white illuminated surface, mounted on a black stand with visible adjustment knob. Includes black power cable. Smartphone mounted on separate adjacent stand. Brand, model, technical specifications, functionality, and full condition details cannot be verified from the image.\n\n7. Suggested Search Tags\nLED panel light, photography light, phone stand, video lighting, lighting kit\n\n8. Information Requiring Seller Confirmation\n- Brand and model\n- Technical specifications (wattage, lumens, color temperature, dimmability)\n- Power source and battery operation\n- Functionality (whether the light turns on and operates correctly)\n- Complete condition, including non-visible wear\n- Included accessories\n- Warranty status','nvidia/nemotron-3.5-super-vl:free','SUCCESS','2026-12-15 01:59:13'),(48,38,'93a51dd6-4a84-4e66-89cb-4552e38fa128','CHAT','Hello','Hello! Ready to help you choose a second-hand laptop. \n\nTo give you the best guidance, just share:\n- Primary use case (browsing, work, programming, gaming, etc.)\n- Budget range\n- Preferred size/weight and minimum battery life\n- Any OS preferences\n\nAlso keep in mind: TetraXchange supports **Cash on Delivery only** for purchases. I\'ll wait for your preferences before diving into specs and what to verify in listings.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 02:00:01'),(49,4,'d709ba3f-fecc-4328-aa60-65e56f5637df','CHAT','hello','Hello! I\'m the AI assistant for TetraXchange. How can I help you today with buying, selling, or exchanging products?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 09:01:27'),(50,7,'9f9f7d87-8dfc-4dd3-9cdb-6c01e8792e5c','CHAT','hello !','Hello! I\'m the AI assistant for TetraXchange, the marketplace for buying, selling, and exchanging products. How can I help you today? Whether you\'re looking to browse listings, list an item, or understand our Cash on Delivery policies, just let me know!','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 09:52:43'),(51,6,NULL,'GENERATE_TITLE','{\"productId\":null,\"title\":\"Power bank\",\"description\":null,\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','Power bank','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 16:42:55'),(52,6,NULL,'GENERATE_TITLE','{\"productId\":null,\"title\":\"power bank\",\"description\":null,\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','power bank','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 16:44:29'),(53,6,NULL,'GENERATE_TITLE','{\"productId\":null,\"title\":\"Xiaomi Mi power bank 20000mah\",\"description\":null,\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','Xiaomi Mi power bank 20000mah','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 16:45:19'),(54,6,NULL,'GENERATE_DESCRIPTION','{\"productId\":null,\"title\":\"Xiaomi Mi power bank 20000mah\",\"description\":null,\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','Xiaomi Mi power bank 20000mah. Portable power bank in the Electronics category.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 16:45:45'),(55,6,NULL,'SUGGEST_PRICE','{\"productId\":null,\"title\":\"Xiaomi Mi power bank 20000mah\",\"description\":null,\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','**Product Identified:**  \n- Title: *Xiaomi Mi power bank 20000mah*  \n- Category: Electronics  \n\n**Confirmed Information from Supplied Data:**  \n- Only the product title and category are provided.  \n- Price, description, condition, technical specifications, text, and comparable prices are all `null`/unsupplied.  \n\n**Qualitative Pricing Factors (General Market Norms – Not Applicable to This Specific Listing):**  \n- **Capacity & Brand:** 20000mAh Xiaomi Mi series power banks are a common mid-range configuration.  \n- **Condition:** Physical state (new, lightly used, heavily worn) and functional state (battery health, charging efficiency, port integrity).  \n- **Accessories:** Presence of original cable, box, manuals, or packaging.  \n- **Age & Warranty:** Manufacturing date, remaining warranty coverage, or out-of-warranty status.  \n- **Cosmetic Wear:** Scratches, dents, button/tactile condition, LED indicator functionality.  \n- **Features:** Input/output port types, fast-charging support, built-in cables, or smart circuitry.  \n- **Market Demand:** General demand for portable power banks in the given region or platform.  \n\n**Missing Information for Price Determination:**  \n- No condition rating is specified.  \n- No technical specifications beyond capacity are confirmed.  \n- No comparable sales data, recent transaction prices, or structured price references are available.  \n- No seller/buyer context (location, urgency, platform, etc.) is supplied.  \n\n**Requirement for Numerical Price Recommendation:**  \nA supported numerical price estimate requires **structured comparable prices** confirming recent, verified transactions of the same model, identical condition, and full specification set. Without these data points, any numerical value would be speculative and unsupported by the supplied marketplace data.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 16:46:12'),(56,6,NULL,'SUGGEST_PRICE','{\"productId\":null,\"title\":\"Xiaomi Mi power bank 20000mah\",\"description\":null,\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":[200,400]}','Comparable Listing Price Analysis\n\nNumber of comparable listings: 2\nMinimum price: 200\nMaximum price: 400\nAverage price: 300.00\nMedian price: 300.00\nPrice spread: 200\n\nSuggested reference price: 300.00\n\nNote: These calculations use supplied comparable\nasking prices, not verified market transactions.\nAll prices must use the same currency.\nProduct condition and specifications may affect\nthe appropriate selling price.\n','JAVA_DETERMINISTIC','SUCCESS','2026-12-15 16:47:01'),(57,6,NULL,'SUGGEST_PRICE','{\"productId\":null,\"title\":\"Xiaomi Mi power bank 20000mah\",\"description\":null,\"category\":\"Electronics\",\"condition\":null,\"price\":null,\"text\":null,\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":[200,400]}','Comparable Listing Price Analysis\n\nNumber of comparable listings: 2\nMinimum price: 200\nMaximum price: 400\nAverage price: 300.00\nMedian price: 300.00\nPrice spread: 200\n\nSuggested reference price: 300.00\n\nNote: These calculations use supplied comparable\nasking prices, not verified market transactions.\nAll prices must use the same currency.\nProduct condition and specifications may affect\nthe appropriate selling price.\n','JAVA_DETERMINISTIC','SUCCESS','2026-12-15 16:47:07'),(58,4,'f729099e-977c-43c3-83f0-83ef94d7d7f1','CHAT','Help me choose a second-hand laptop.','To help you choose a second-hand laptop, I\'ll need a few details about your needs. Could you share:\n\n- **Budget range** (including any additional costs like accessories or immediate repairs)\n- **Primary use case** (e.g., schoolwork, office work, video editing, light gaming, general browsing)\n- **Preferred form factor** (compact ultrabook, 15–16″ workhorse, etc.)\n- **Any must-have specs** (minimum RAM, storage capacity, battery life, screen resolution, operating system)\n- **How long you need it to last** and whether portability is a priority\n\nOnce I have these, I can help you evaluate listings, identify common red flags in second-hand ads, and walk through what to check before buying. \n\n**TetraXchange payment policy:** The platform supports Cash on Delivery only. I\'ll keep that in mind when reviewing any specific listings you\'re considering.\n\nFeel free to share as much or as little as you\'d like–I\'m here to help you make an informed decision without inventing product details or prices.','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 17:25:36'),(59,4,NULL,'ANALYZE_IMAGE','Product image: image/webp','1. Product Identification\n- Product type: Laptop computer\n- Brand: Acer (logo visible below the screen)\n- Model: Not clearly visible; identification uncertain\n\n2. Visible Characteristics\n- Silver/grey laptop chassis\n- Black keyboard and black screen bezel\n- Integrated touchpad below the keyboard\n- Screen displaying a Windows Start interface with colorful tiles\n- \"acer\" logo centered below the display\n- Small webcam visible at the top center of the screen bezel\n- Transparent/checkerboard background in the image\n\n3. Suggested Category\n- Electronics > Computers > Laptops (suggested classification, not confirmed)\n\n4. Visible Condition\n- No obvious scratches, dents, or cracks visible from this angle\n- Full physical condition and functionality cannot be determined from the image\n- Hidden wear or defects cannot be ruled out\n\n5. Suggested Product Title\nAcer Silver Laptop Computer with Windows Display\n\n6. Suggested Product Description\nAcer laptop with a silver chassis, black keyboard, and black screen bezel. The screen shows a Windows Start interface. The model number, technical specifications, functionality, and complete condition are not visible in the image and require seller confirmation.\n\n7. Suggested Search Tags\nlaptop, acer, windows, computer, silver laptop\n\n8. Information Requiring Seller Confirmation\n- Exact model number\n- Technical specifications (processor, memory, storage, screen size)\n- Functional status and battery condition\n- Included accessories such as charger\n- Warranty status\n- Authenticity\n- Complete physical condition','nvidia/nemotron-3.5-super-vl:free','SUCCESS','2026-12-15 17:28:43'),(60,4,NULL,'SMART_SEARCH','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"find me a laptop under 3000 yuan\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\"keyword\":null,\"category\":\"laptop\",\"condition\":null,\"minPrice\":null,\"maxPrice\":3000,\"sortBy\":null}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 17:30:10'),(61,4,NULL,'SMART_SEARCH','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"find me a laptop under 2000 yuan\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\"keyword\":\"laptop\",\"category\":null,\"condition\":null,\"minPrice\":null,\"maxPrice\":2000,\"sortBy\":null}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 17:30:53'),(62,4,NULL,'TRANSLATE','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"Hello How are you?\",\"context\":null,\"targetLanguage\":\"Chinese (Simplified)\",\"items\":null,\"comparablePrices\":null}','你好，你好吗？','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 17:32:11'),(63,4,NULL,'TRANSLATE','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"Hello How are you?\",\"context\":null,\"targetLanguage\":\"Bengali\",\"items\":null,\"comparablePrices\":null}','হ্যালো, কেমন আছেন?','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 17:32:31'),(64,4,NULL,'DETECT_SCAM','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"Meet me outside tetraxchange.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\n    \"riskLevel\": \"LOW\",\n    \"indicators\": [],\n    \"recommendation\": \"No scam indicators detected. This appears to be a normal marketplace meeting arrangement. Always verify product details and use Cash on Delivery as per marketplace policy.\"\n}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 17:34:02'),(65,4,NULL,'DETECT_SCAM','{\"productId\":null,\"title\":null,\"description\":null,\"category\":null,\"condition\":null,\"price\":null,\"text\":\"order from me outside tetraxchange.\",\"context\":null,\"targetLanguage\":null,\"items\":null,\"comparablePrices\":null}','{\n    \"riskLevel\": \"MEDIUM\",\n    \"indicators\": [\"Request to conduct transaction outside TetraXchange platform, bypassing Cash on Delivery payment policy.\"],\n    \"recommendation\": \"Do not comply with requests to move transactions off-platform. All TetraXchange purchases must use the Cash on Delivery system within the marketplace. Verify the buyer/seller identity inside TetraXchange and report any off-platform requests.\"\n}','nvidia/nemotron-3.5-lightning:free','SUCCESS','2026-12-15 17:34:41');
/*!40000 ALTER TABLE `ai_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `auction_participants`
--

DROP TABLE IF EXISTS `auction_participants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auction_participants` (
  `auction_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `joined_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`auction_id`,`user_id`),
  KEY `idx_participant_user` (`user_id`),
  CONSTRAINT `fk_participant_auction` FOREIGN KEY (`auction_id`) REFERENCES `auctions` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auction_participants`
--

LOCK TABLES `auction_participants` WRITE;
/*!40000 ALTER TABLE `auction_participants` DISABLE KEYS */;
INSERT INTO `auction_participants` VALUES (2,4,'2026-12-11 02:42:46.606476'),(2,6,'2026-12-11 02:42:46.817539'),(2,8,'2026-12-11 02:42:46.923884'),(2,10,'2026-12-11 02:42:47.029734'),(2,11,'2026-12-11 02:42:47.097097'),(6,4,'2026-12-14 01:30:48.188663'),(6,33,'2026-12-14 01:30:30.623707'),(6,34,'2026-12-14 01:30:58.307933'),(6,35,'2026-12-14 01:31:03.298958'),(6,36,'2026-12-14 01:31:12.736653'),(7,4,'2026-12-14 02:18:19.916498'),(7,33,'2026-12-14 02:18:25.948623'),(7,34,'2026-12-14 02:18:28.960938'),(7,35,'2026-12-14 02:18:33.759786'),(7,36,'2026-12-14 02:18:23.481172'),(8,4,'2026-12-14 06:55:26.501650'),(8,5,'2026-12-14 06:55:27.999752'),(8,8,'2026-12-14 06:55:45.681093'),(8,36,'2026-12-14 06:55:26.652755'),(8,37,'2026-12-14 06:55:41.570634'),(9,4,'2026-12-14 07:21:01.147428'),(9,5,'2026-12-14 07:20:45.135736'),(9,7,'2026-12-14 07:21:16.818928'),(9,8,'2026-12-14 07:20:57.191934'),(9,36,'2026-12-14 07:21:20.383238'),(11,8,'2026-12-14 08:48:57.669853'),(11,34,'2026-12-14 08:49:03.355330'),(12,4,'2026-12-14 08:59:02.092311'),(12,8,'2026-12-14 08:59:08.795954'),(12,34,'2026-12-14 08:59:06.175812'),(12,35,'2026-12-14 08:58:55.834325'),(12,36,'2026-12-14 08:58:58.335157'),(13,4,'2026-12-14 16:06:37.996006'),(13,5,'2026-12-14 16:06:45.031527'),(13,8,'2026-12-14 16:06:40.581757'),(13,34,'2026-12-14 16:06:50.136247'),(13,36,'2026-12-14 16:06:42.941267');
/*!40000 ALTER TABLE `auction_participants` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `auction_requests`
--

DROP TABLE IF EXISTS `auction_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auction_requests` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `seller_id` bigint NOT NULL,
  `proposed_starting_price` decimal(12,2) NOT NULL,
  `seller_note` varchar(1000) DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'PENDING',
  `reviewed_by` bigint DEFAULT NULL,
  `reviewed_at` datetime(6) DEFAULT NULL,
  `review_note` varchar(1000) DEFAULT NULL,
  `auction_id` bigint DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_request_auction` (`auction_id`),
  KEY `idx_request_seller` (`seller_id`),
  KEY `idx_request_product` (`product_id`),
  KEY `idx_request_status` (`status`),
  CONSTRAINT `fk_request_auction` FOREIGN KEY (`auction_id`) REFERENCES `auctions` (`id`),
  CONSTRAINT `chk_request_price` CHECK ((`proposed_starting_price` > 0)),
  CONSTRAINT `chk_request_status` CHECK ((`status` in (_utf8mb4'PENDING',_utf8mb4'APPROVED',_utf8mb4'REJECTED',_utf8mb4'WITHDRAWN')))
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auction_requests`
--

LOCK TABLES `auction_requests` WRITE;
/*!40000 ALTER TABLE `auction_requests` DISABLE KEYS */;
INSERT INTO `auction_requests` VALUES (1,36,6,798.01,'','APPROVED',9,'2026-12-13 18:06:50.486946','',4,'2026-12-14 01:41:03.425096','2026-12-14 02:06:50.486946'),(2,27,6,85.01,'','APPROVED',9,'2026-12-14 01:17:23.858406','',5,'2026-12-14 09:16:21.313311','2026-12-14 09:17:23.858406'),(3,48,6,359.01,'','APPROVED',9,'2026-12-14 02:16:33.392848','',7,'2026-12-14 09:25:37.248363','2026-12-14 10:16:33.392848'),(4,46,6,20.01,'','APPROVED',9,'2026-12-14 01:28:20.728510','chalooooooooo',6,'2026-12-14 09:27:12.032226','2026-12-14 09:28:20.728510'),(5,36,6,398.01,'','APPROVED',9,'2026-12-14 06:53:09.617583','',8,'2026-12-14 14:51:13.218596','2026-12-14 14:53:09.617583'),(6,22,6,49.01,'','APPROVED',9,'2026-12-14 07:19:54.549060','',9,'2026-12-14 15:19:28.246956','2026-12-14 15:19:54.549060'),(7,18,6,109.01,'','APPROVED',9,'2026-12-14 08:33:42.096913','',10,'2026-12-14 16:31:32.722365','2026-12-14 16:33:42.096913'),(8,30,6,129.01,'','APPROVED',9,'2026-12-14 08:45:54.285426','',11,'2026-12-14 16:44:32.620132','2026-12-14 16:45:54.285426'),(9,29,6,39.01,'','APPROVED',9,'2026-12-14 08:52:13.776884','',12,'2026-12-14 16:50:59.937836','2026-12-14 16:52:13.776884'),(10,24,6,39.01,'','APPROVED',9,'2026-12-14 16:01:02.351777','',13,'2026-12-15 00:00:18.664729','2026-12-15 00:01:02.351777');
/*!40000 ALTER TABLE `auction_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `auction_schedule_guard`
--

DROP TABLE IF EXISTS `auction_schedule_guard`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auction_schedule_guard` (
  `id` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auction_schedule_guard`
--

LOCK TABLES `auction_schedule_guard` WRITE;
/*!40000 ALTER TABLE `auction_schedule_guard` DISABLE KEYS */;
INSERT INTO `auction_schedule_guard` VALUES (1);
/*!40000 ALTER TABLE `auction_schedule_guard` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `auction_settlements`
--

DROP TABLE IF EXISTS `auction_settlements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auction_settlements` (
  `auction_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `seller_id` bigint NOT NULL,
  `winner_user_id` bigint NOT NULL,
  `amount` decimal(12,2) NOT NULL,
  `step` varchar(30) NOT NULL DEFAULT 'RESERVE',
  `order_id` varchar(64) DEFAULT NULL,
  `next_attempt_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `lease_token` varchar(64) DEFAULT NULL,
  `lease_until` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`auction_id`),
  KEY `idx_settlement_retry` (`step`,`next_attempt_at`),
  KEY `idx_settlement_winner` (`winner_user_id`),
  CONSTRAINT `fk_settlement_auction` FOREIGN KEY (`auction_id`) REFERENCES `auctions` (`id`),
  CONSTRAINT `auction_settlements_chk_1` CHECK ((`amount` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auction_settlements`
--

LOCK TABLES `auction_settlements` WRITE;
/*!40000 ALTER TABLE `auction_settlements` DISABLE KEYS */;
INSERT INTO `auction_settlements` VALUES (2,49,5,4,204.00,'DONE','14','2026-12-11 02:47:48.338967',NULL,NULL),(6,46,6,4,85.11,'DONE','15','2026-12-14 01:36:14.806851',NULL,NULL),(7,48,6,4,374.13,'DONE','13','2026-12-14 02:23:35.651222',NULL,NULL),(9,22,6,36,159.09,'FAILED',NULL,'2026-12-14 07:26:22.187670',NULL,NULL),(13,24,6,4,79.22,'DONE','16','2026-12-14 16:11:51.803991',NULL,NULL);
/*!40000 ALTER TABLE `auction_settlements` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `auctions`
--

DROP TABLE IF EXISTS `auctions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auctions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `auction_date` date NOT NULL,
  `starts_at` datetime(6) NOT NULL,
  `entry_closes_at` datetime(6) DEFAULT NULL,
  `ends_at` datetime(6) DEFAULT NULL,
  `product_id` bigint DEFAULT NULL,
  `seller_id` bigint DEFAULT NULL,
  `starting_price` decimal(12,2) DEFAULT NULL,
  `capacity` int NOT NULL DEFAULT '5',
  `joined_count` int NOT NULL DEFAULT '0',
  `status` varchar(20) NOT NULL DEFAULT 'SCHEDULED',
  `highest_bid_id` bigint DEFAULT NULL,
  `highest_amount` decimal(12,2) DEFAULT NULL,
  `winner_user_id` bigint DEFAULT NULL,
  `revision` bigint NOT NULL DEFAULT '0',
  `stock_reserved` tinyint(1) NOT NULL DEFAULT '0',
  `checkout_deadline` datetime(6) DEFAULT NULL,
  `cancelled_by` bigint DEFAULT NULL,
  `cancellation_reason` varchar(1000) DEFAULT NULL,
  `cancelled_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_auction_status` (`status`),
  KEY `idx_auction_product` (`product_id`),
  KEY `idx_auction_seller` (`seller_id`),
  KEY `idx_auction_winner` (`winner_user_id`),
  KEY `idx_auction_entry_closes` (`entry_closes_at`),
  KEY `idx_auction_ends` (`ends_at`),
  KEY `idx_auction_date` (`auction_date`),
  KEY `idx_auction_schedule` (`status`,`starts_at`),
  KEY `idx_auction_checkout_deadline` (`status`,`checkout_deadline`),
  CONSTRAINT `auctions_chk_1` CHECK ((`capacity` between 5 and 10)),
  CONSTRAINT `auctions_chk_2` CHECK ((`joined_count` between 0 and `capacity`)),
  CONSTRAINT `auctions_chk_3` CHECK ((`starting_price` >= 0)),
  CONSTRAINT `auctions_chk_4` CHECK ((`highest_amount` >= 0)),
  CONSTRAINT `auctions_chk_5` CHECK ((`revision` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auctions`
--

LOCK TABLES `auctions` WRITE;
/*!40000 ALTER TABLE `auctions` DISABLE KEYS */;
INSERT INTO `auctions` VALUES (1,'2026-12-12','2026-12-12 13:57:02.000000','2026-12-12 13:59:06.594242',NULL,231,30,12.00,5,0,'CANCELLED',NULL,NULL,NULL,2,0,NULL,NULL,NULL,NULL),(2,'2026-12-11','2026-12-11 02:42:04.352145','2026-12-11 02:44:41.044334','2026-12-11 02:47:47.094996',49,5,199.00,5,5,'COMPLETED',1,204.00,4,20,0,NULL,NULL,NULL,NULL),(3,'2026-12-13','2026-12-12 22:57:29.000000',NULL,NULL,NULL,NULL,NULL,5,0,'CANCELLED',NULL,NULL,NULL,1,0,NULL,NULL,'Legacy automated auction disabled','2026-12-12 14:34:25.466647'),(4,'2026-12-14','2026-12-14 01:10:00.000000','2026-12-14 01:12:02.246685',NULL,36,6,798.01,5,0,'CANCELLED',NULL,NULL,NULL,2,0,NULL,NULL,NULL,NULL),(5,'2026-12-14','2026-12-14 01:19:00.000000','2026-12-14 01:21:01.517908',NULL,27,6,85.01,5,0,'CANCELLED',NULL,NULL,NULL,2,0,NULL,NULL,NULL,NULL),(6,'2026-12-14','2026-12-14 01:29:29.000000','2026-12-14 01:31:31.549026','2026-12-14 01:36:12.732589',46,6,20.01,5,5,'COMPLETED',13,85.11,4,20,0,'2026-12-15 01:36:14.848559',NULL,NULL,NULL),(7,'2026-12-14','2026-12-14 02:18:16.000000','2026-12-14 02:20:16.756461','2026-12-14 02:23:33.758515',48,6,359.01,5,5,'COMPLETED',26,374.13,4,21,0,'2026-12-15 02:23:35.659165',NULL,NULL,NULL),(8,'2026-12-14','2026-12-14 06:55:00.000000','2026-12-14 06:57:00.953880','2026-12-14 07:00:45.679407',36,6,398.01,5,5,'CANCELLED',NULL,NULL,NULL,7,0,NULL,NULL,NULL,NULL),(9,'2026-12-14','2026-12-14 07:20:39.000000','2026-12-14 07:22:39.308326','2026-12-14 07:26:20.381507',22,6,49.01,5,5,'CANCELLED',35,159.09,36,17,0,'2026-12-15 07:26:22.196257',NULL,NULL,NULL),(10,'2026-12-14','2026-12-14 08:36:23.000000','2026-12-14 08:38:31.228788',NULL,18,6,109.01,5,0,'CANCELLED',NULL,NULL,NULL,2,0,NULL,NULL,NULL,NULL),(11,'2026-12-14','2026-12-14 08:48:27.000000','2026-12-14 08:50:31.831649',NULL,30,6,129.01,5,2,'CANCELLED',NULL,NULL,NULL,4,0,NULL,NULL,NULL,NULL),(12,'2026-12-14','2026-12-14 08:58:54.000000','2026-12-14 09:00:54.184357','2026-12-14 09:04:08.794141',29,6,39.01,5,5,'CANCELLED',NULL,NULL,NULL,7,0,NULL,NULL,NULL,NULL),(13,'2026-12-15','2026-12-14 16:06:31.000000','2026-12-14 16:08:32.211488','2026-12-14 16:11:50.133502',24,6,39.01,5,5,'COMPLETED',57,79.22,4,30,0,'2026-12-15 16:11:51.847923',NULL,NULL,NULL);
/*!40000 ALTER TABLE `auctions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `bids`
--

DROP TABLE IF EXISTS `bids`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bids` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `auction_id` bigint NOT NULL,
  `bidder_id` bigint NOT NULL,
  `request_id` varchar(36) NOT NULL,
  `amount` decimal(12,2) NOT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bid_request` (`auction_id`,`bidder_id`,`request_id`),
  KEY `idx_bid_auction_amount` (`auction_id`,`amount`),
  KEY `idx_bid_bidder` (`bidder_id`),
  CONSTRAINT `fk_bid_auction` FOREIGN KEY (`auction_id`) REFERENCES `auctions` (`id`),
  CONSTRAINT `bids_chk_1` CHECK ((`amount` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=58 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bids`
--

LOCK TABLES `bids` WRITE;
/*!40000 ALTER TABLE `bids` DISABLE KEYS */;
INSERT INTO `bids` VALUES (1,2,4,'741e64b8-738c-4c12-932a-ae2271f721ab',204.00,'2026-12-11 02:42:59.637154'),(2,6,36,'4820d0f3-d6ab-4617-9d19-e58baec36e8e',20.01,'2026-12-14 01:31:20.438545'),(3,6,33,'7642b254-72ac-4fb3-9c9d-734a8f6e6c80',35.02,'2026-12-14 01:31:57.922450'),(4,6,36,'a3e49cdb-3b28-4668-b09d-abd9e27cc224',45.03,'2026-12-14 01:32:18.427950'),(5,6,33,'167180e6-c63a-47b5-b871-95da3ad1135b',45.04,'2026-12-14 01:32:30.870330'),(6,6,33,'f380514b-3d87-4ee3-8323-e0a051252df7',55.05,'2026-12-14 01:33:20.189475'),(7,6,35,'1debd114-9a41-421a-9271-77f3baa19018',65.05,'2026-12-14 01:33:31.805809'),(8,6,33,'2ba82579-c181-4c74-bf2e-4f6982055ff3',70.06,'2026-12-14 01:33:49.164412'),(9,6,35,'8e986bb7-07fc-4c9c-95d7-4f73c3ae23fd',75.07,'2026-12-14 01:34:19.982554'),(10,6,35,'c4f6c532-afc5-47cc-b48f-4285dae42d32',75.08,'2026-12-14 01:34:56.146294'),(11,6,34,'5b5c9c98-cd31-456c-80c4-0ebc3b210673',75.09,'2026-12-14 01:35:06.061575'),(12,6,35,'ac1332c2-d9a3-4180-859e-bb403d522b2d',75.10,'2026-12-14 01:35:11.561435'),(13,6,4,'262e92dc-8ad9-4759-bd8b-69176b7ffcc9',85.11,'2026-12-14 01:35:24.429646'),(14,7,35,'2c83149b-036a-4d6d-813c-c64a2cbf9e6f',359.01,'2026-12-14 02:18:58.920360'),(15,7,4,'a5d1808c-f18e-4132-a14b-d086c6093534',359.02,'2026-12-14 02:19:05.300934'),(16,7,36,'efa6a64b-6626-414e-92f4-42d6b24aaca4',359.03,'2026-12-14 02:19:10.315097'),(17,7,33,'0a631191-5f39-48c3-b7ab-50ac86b80681',359.04,'2026-12-14 02:19:18.722661'),(18,7,34,'024e91e0-ac32-4331-8271-52c787485329',359.05,'2026-12-14 02:19:28.838937'),(19,7,35,'94f789da-5a58-4040-b3b3-477621802d5d',359.06,'2026-12-14 02:19:34.900392'),(20,7,4,'752754b0-041d-4ebb-9de8-c0e334175f1e',364.07,'2026-12-14 02:19:44.336908'),(21,7,4,'19b1664f-3e77-4a17-b6b8-c59f0f5177d8',364.08,'2026-12-14 02:20:05.633394'),(22,7,4,'362ce79a-01e2-47b3-9b50-c3759fb18f84',364.09,'2026-12-14 02:20:17.542341'),(23,7,4,'6d80745e-3537-489b-8302-49a5fd99c6e8',369.10,'2026-12-14 02:20:30.789000'),(24,7,36,'28c0ee7b-5f90-4509-a2c7-ed569c4791be',369.11,'2026-12-14 02:20:40.693279'),(25,7,4,'22cec8d7-ce3d-435a-80df-e405d03e42bd',369.12,'2026-12-14 02:20:47.833225'),(26,7,4,'f0377db6-2c48-4a71-bb80-1a21109c08d9',374.13,'2026-12-14 02:20:51.614756'),(27,9,36,'4fce8d43-4e21-4d51-8159-c9ad03b0cfc2',54.01,'2026-12-14 07:21:58.263755'),(28,9,36,'3dad7248-5eb7-479d-84cf-26189ad0f907',54.02,'2026-12-14 07:22:03.089660'),(29,9,36,'dfd83f92-31f7-4d31-b679-a54a2ab3eda2',64.03,'2026-12-14 07:22:15.073378'),(30,9,36,'7a1ff723-cb59-49ee-ba83-7f5d90d09af8',89.04,'2026-12-14 07:22:32.576788'),(31,9,36,'0ad6ea48-685c-4bd7-9e86-f968e96a4990',109.05,'2026-12-14 07:23:05.527314'),(32,9,36,'1a03ca05-ba47-49bd-87e2-c75d8b46cddd',109.06,'2026-12-14 07:23:38.286094'),(33,9,36,'29861fc3-a6ae-4618-9d9a-3f839efbe58e',129.07,'2026-12-14 07:23:50.844315'),(34,9,36,'8981102b-bb67-46ec-9bd1-fa6cfa5ff163',139.08,'2026-12-14 07:24:37.489700'),(35,9,36,'667c2c9e-8412-4f2c-8f0d-e55fbbe234a6',159.09,'2026-12-14 07:25:14.202332'),(36,13,34,'11d94b99-cb0d-4830-8f29-20667fb59751',39.01,'2026-12-14 16:06:55.563120'),(37,13,5,'43f0747e-afd9-41c4-b6ce-aff866b5e13a',39.02,'2026-12-14 16:07:01.902708'),(38,13,36,'914cab2c-f823-4485-9e0b-1dae89d33060',39.03,'2026-12-14 16:07:06.598748'),(39,13,8,'1c6d1696-aaf6-4ed0-bcc0-310f6221308c',39.04,'2026-12-14 16:07:10.972316'),(40,13,4,'1d908fda-8226-4439-90d9-83a4f76f5e4a',39.05,'2026-12-14 16:07:15.328375'),(41,13,4,'43736ccb-a43a-4e22-9f0e-4ff0fc0e2f7b',44.06,'2026-12-14 16:07:20.146091'),(42,13,8,'63a1bbe3-06f6-4c8a-b743-52fa1bf1ac95',49.07,'2026-12-14 16:07:27.555452'),(43,13,36,'3e5907d2-ad10-4c76-abfe-d83f8fe2ac40',49.08,'2026-12-14 16:07:35.182781'),(44,13,36,'15ab0321-b336-4b06-a1c5-a2fd05b8bc9e',69.09,'2026-12-14 16:07:38.203117'),(45,13,5,'52493ad8-11f1-4373-9eee-ca7314abcc18',74.10,'2026-12-14 16:07:42.446529'),(46,13,4,'1a2fe955-7aa7-4a34-b270-cd59b636dedf',74.11,'2026-12-14 16:07:46.005724'),(47,13,4,'de643c9b-a4be-4fb2-a6fb-303a675f9a71',74.12,'2026-12-14 16:08:03.525247'),(48,13,4,'9f7551ad-6120-499b-8710-e698624b4ae1',74.13,'2026-12-14 16:08:37.460246'),(49,13,4,'1e01a420-9bdd-4906-84d1-81022b05c786',79.14,'2026-12-14 16:08:40.275645'),(50,13,4,'78c438e6-bfd6-4fe0-95f8-b1729ea25aad',79.15,'2026-12-14 16:09:43.362547'),(51,13,8,'893f6f1a-9b17-468d-8a00-94b3bde07cab',79.16,'2026-12-14 16:09:48.112117'),(52,13,36,'c3970b41-5f84-4ad6-9ed3-abb94f9a7d37',79.17,'2026-12-14 16:09:50.827726'),(53,13,5,'cfa140cf-3fdc-42d6-b869-52d0abdab2d9',79.18,'2026-12-14 16:09:54.386139'),(54,13,34,'7eb1c2db-d097-40ca-8d87-209000de81cd',79.19,'2026-12-14 16:09:58.939332'),(55,13,4,'0fc86d99-7251-44a8-9291-f9a95f0fa081',79.20,'2026-12-14 16:10:20.070725'),(56,13,4,'ca1b7a0b-bda6-400a-a6a9-77f171ae5878',79.21,'2026-12-14 16:10:34.923026'),(57,13,4,'583596ff-3309-4dc6-80e6-1819f03ff127',79.22,'2026-12-14 16:11:36.655609');
/*!40000 ALTER TABLE `bids` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chat_conversations`
--

DROP TABLE IF EXISTS `chat_conversations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_conversations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `buyer_id` bigint NOT NULL,
  `seller_id` bigint NOT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_chat_conversation` (`product_id`,`buyer_id`,`seller_id`),
  KEY `idx_chat_buyer` (`buyer_id`),
  KEY `idx_chat_seller` (`seller_id`),
  KEY `idx_chat_updated` (`updated_at`),
  CONSTRAINT `chk_chat_participants` CHECK ((`buyer_id` <> `seller_id`))
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chat_conversations`
--

LOCK TABLES `chat_conversations` WRITE;
/*!40000 ALTER TABLE `chat_conversations` DISABLE KEYS */;
INSERT INTO `chat_conversations` VALUES (1,50,4,6,'2026-12-11 15:16:52.357307','2026-12-15 18:39:31.332179'),(2,218,4,29,'2026-12-11 16:05:42.343652','2026-12-11 16:05:54.617614'),(3,36,5,6,'2026-12-14 14:55:53.462758','2026-12-14 14:55:53.462758'),(4,22,5,6,'2026-12-14 15:26:42.579189','2026-12-15 00:43:58.115146'),(5,237,35,30,'2026-12-14 17:17:22.559172','2026-12-14 17:17:22.559172'),(6,224,38,30,'2026-12-15 01:49:28.380469','2026-12-15 01:49:28.380469'),(7,15,38,6,'2026-12-15 01:50:07.854553','2026-12-15 01:54:58.210129');
/*!40000 ALTER TABLE `chat_conversations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chat_hidden_conversations`
--

DROP TABLE IF EXISTS `chat_hidden_conversations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_hidden_conversations` (
  `conversation_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `hidden_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`conversation_id`,`user_id`),
  KEY `idx_hidden_conversation_user` (`user_id`),
  CONSTRAINT `fk_hidden_chat_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversations` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chat_hidden_conversations`
--

LOCK TABLES `chat_hidden_conversations` WRITE;
/*!40000 ALTER TABLE `chat_hidden_conversations` DISABLE KEYS */;
INSERT INTO `chat_hidden_conversations` VALUES (3,5,'2026-12-15 00:33:07.672056'),(3,6,'2026-12-15 00:33:34.667978'),(7,6,'2026-12-15 16:48:46.274722');
/*!40000 ALTER TABLE `chat_hidden_conversations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chat_hidden_messages`
--

DROP TABLE IF EXISTS `chat_hidden_messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_hidden_messages` (
  `message_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `hidden_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`message_id`,`user_id`),
  KEY `idx_hidden_message_user` (`user_id`),
  CONSTRAINT `fk_hidden_chat_message` FOREIGN KEY (`message_id`) REFERENCES `chat_messages` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chat_hidden_messages`
--

LOCK TABLES `chat_hidden_messages` WRITE;
/*!40000 ALTER TABLE `chat_hidden_messages` DISABLE KEYS */;
INSERT INTO `chat_hidden_messages` VALUES (5,4,'2026-12-12 19:30:19.027003'),(5,6,'2026-12-15 16:48:41.868396'),(7,6,'2026-12-15 16:48:38.553626'),(12,6,'2026-12-15 16:48:35.114131'),(13,6,'2026-12-15 16:48:31.782498'),(15,38,'2026-12-15 01:55:37.870142'),(16,6,'2026-12-15 16:48:28.372156'),(17,6,'2026-12-15 16:48:23.241113'),(18,6,'2026-12-15 16:48:17.829643');
/*!40000 ALTER TABLE `chat_hidden_messages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chat_messages`
--

DROP TABLE IF EXISTS `chat_messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_messages` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `conversation_id` bigint NOT NULL,
  `sender_id` bigint NOT NULL,
  `request_id` char(36) NOT NULL,
  `content` varchar(2000) NOT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT '0',
  `read_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `edited_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_chat_message_request` (`sender_id`,`request_id`),
  KEY `idx_chat_message_history` (`conversation_id`,`id`),
  KEY `idx_chat_unread` (`conversation_id`,`is_read`,`sender_id`),
  CONSTRAINT `fk_chat_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversations` (`id`),
  CONSTRAINT `chk_chat_message_read` CHECK ((`is_read` in (0,1)))
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chat_messages`
--

LOCK TABLES `chat_messages` WRITE;
/*!40000 ALTER TABLE `chat_messages` DISABLE KEYS */;
INSERT INTO `chat_messages` VALUES (1,1,4,'40d9d649-ee45-45b9-852f-15132f5ce88d','Hello boss.',1,'2026-12-11 15:17:50.615617','2026-12-11 15:17:02.201997',NULL,NULL),(2,1,6,'e29e12c1-20ad-4ae4-a880-bcac89fd4fc0','ki somosshhaa',1,'2026-12-11 15:18:08.326928','2026-12-11 15:17:58.350565',NULL,NULL),(3,1,4,'387a4e67-8bf3-4fe6-9f69-abd8f6a02f76','hono somossha nai',1,'2026-12-11 15:18:21.328011','2026-12-11 15:18:09.763141',NULL,NULL),(4,1,6,'ccd736b0-6c77-496d-98fe-c4f02a8b52fd','kichu lagibu naa?',1,'2026-12-11 15:19:08.121984','2026-12-11 15:19:00.846774',NULL,NULL),(5,1,4,'594c6f7f-38f4-481f-9b9e-37d8e1b604e7','obosshoi lagibuu',1,'2026-12-11 15:19:18.744671','2026-12-11 15:19:12.674007',NULL,NULL),(6,2,4,'763a8452-9675-490f-aaaa-c8293e6fe35e','Bhai mujhe ye chaiye',0,NULL,'2026-12-11 16:05:54.546687',NULL,NULL),(7,1,4,'227f727a-fc72-4a1b-b0ac-177fd65e47fa','hello',1,'2026-12-12 22:47:44.048938','2026-12-12 19:30:06.429783',NULL,NULL),(8,4,5,'46d126c8-0547-4d27-a4d5-bc0cb758bf4c','hello',1,'2026-12-15 00:33:36.383398','2026-12-15 00:32:56.876563',NULL,NULL),(9,4,5,'c14925fb-2884-487a-b070-ee02256e3760','kiree bodda',1,'2026-12-15 00:41:47.593081','2026-12-15 00:41:39.054620',NULL,NULL),(10,4,5,'5e255237-824e-47bc-aa57-6b4b5fbb1800','helloooo',1,'2026-12-15 00:58:54.399010','2026-12-15 00:42:40.778896',NULL,NULL),(11,4,5,'030552d0-72f8-4fb4-9085-cd92ef1df66c','yooo',1,'2026-12-15 00:58:54.399010','2026-12-15 00:43:58.105422',NULL,NULL),(12,1,4,'acf21fb2-cd2b-48ca-9d38-b491f3bb2bde','bodda',1,'2026-12-15 01:01:44.739810','2026-12-15 01:00:56.967240',NULL,NULL),(13,1,4,'dbc475c0-8743-4a89-b22d-a34a9e778e8a','hello',1,'2026-12-15 01:53:45.034177','2026-12-15 01:51:25.236530',NULL,NULL),(14,7,6,'d27ad67e-5da7-4b24-adc5-98529021f122','uhhh',1,'2026-12-15 01:54:21.579722','2026-12-15 01:54:00.199106',NULL,NULL),(15,7,6,'71447294-3b1a-4f2a-b5c9-ab517fde92a0','t7r6rf',1,'2026-12-15 01:55:25.936496','2026-12-15 01:54:58.202127',NULL,NULL),(16,1,4,'78206398-fd0a-4a3f-a4cf-b09ef2720357','hugug',1,'2026-12-15 01:58:31.711689','2026-12-15 01:55:34.262632',NULL,NULL),(17,1,4,'a97f5abb-5305-4bc3-86e2-2787d04a090d','hello',1,'2026-12-15 09:04:40.135784','2026-12-15 09:04:33.779418',NULL,NULL),(18,1,4,'0a46e8e6-bd80-4cde-9935-f862a95386e0','hii',1,'2026-12-15 09:51:18.729420','2026-12-15 09:51:01.011800',NULL,NULL),(19,1,6,'8fe33be2-f506-48b5-aea9-188e2aab4262','Hello',0,NULL,'2026-12-15 16:48:50.910084',NULL,NULL),(20,1,6,'c56c8a74-1b67-47f5-8724-3667a34bbc99','hello',0,NULL,'2026-12-15 18:39:31.292018',NULL,'2026-12-15 18:39:43.001060');
/*!40000 ALTER TABLE `chat_messages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `identity`
--

DROP TABLE IF EXISTS `identity`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `identity` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `email` varchar(254) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(20) NOT NULL DEFAULT 'BUYER' COMMENT 'BUYER, SELLER, ADMIN',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `identity`
--

LOCK TABLES `identity` WRITE;
/*!40000 ALTER TABLE `identity` DISABLE KEYS */;
INSERT INTO `identity` VALUES (1,'test_buyer','buyer@example.com','$2a$10$.1pxJRH2o19X4F6XTpJOOuhk7NNFGVC4hWpreTLqcJnhjsqJGhnWG','BUYER',1,'2026-12-07 23:24:00'),(3,'test_seller','seller@example.com','$2a$10$iDX/Qv/gg8m8j.LBnEMjrOB1bmyW4ant6eEyWSbBQZdUAvP5pn4Sa','SELLER',1,'2026-12-07 23:29:50'),(6,'sabbir','sabbir@example.com','$2a$10$KcmMEIt1eIt9rq7JbUdqX.ObeffFFCxvOEUpWwAmjPE0ExcZ2GO86','BUYER',1,'2026-12-08 01:11:04'),(7,'shaon','shaon@example.com','$2a$10$KcmMEIt1eIt9rq7JbUdqX.ObeffFFCxvOEUpWwAmjPE0ExcZ2GO86','SELLER',1,'2026-12-08 01:11:04'),(8,'sahedul','sahedul@example.com','$2a$10$KcmMEIt1eIt9rq7JbUdqX.ObeffFFCxvOEUpWwAmjPE0ExcZ2GO86','SELLER',1,'2026-12-08 01:11:04'),(9,'foysal','foysal@example.com','$2a$10$KcmMEIt1eIt9rq7JbUdqX.ObeffFFCxvOEUpWwAmjPE0ExcZ2GO86','BUYER',1,'2026-12-08 01:11:04'),(12,'babuvaiya','babuvaiya@stargarage.com','$2a$10$HXk74.wPmRh.9On4i1ZJuOnTsB1pPRJkU0L0CLKpKqrC3O.qwhgA6','SELLER',1,'2026-12-08 16:22:32'),(14,'sabbir1','smdmahamudulhasansabbir@gmail.com','$2a$10$05fcR3RxeL5Vra.3e8KGfOEyk1s6I5//6xBMUiqu/5ymCMovPSyku','SELLER',1,'2026-12-08 16:40:01'),(15,'admin','admin@tetraxchange.local','$2a$10$qcTNRTXEMFsXxyYgBB7E8.Z70f0GD2oMtTXibbvEioOuFUTflqRra','ADMIN',1,'2026-12-10 12:01:26'),(16,'auction_test01','auction01@example.com','$2a$10$66swNnXBHAL7Eeau4LEUu.WiDKeSDJibv7kNbYnVp52Q14H/9pY.6','BUYER',1,'2026-12-11 09:55:55'),(17,'auction_test02','auction02@example.com','$2a$10$1EZKPOlFF9g8FasZTex7eu2Ba7fq8jEvxi8yoFF1ocwJc6LgolpZa','BUYER',1,'2026-12-11 09:55:57'),(18,'auction_test03','auction03@example.com','$2a$10$laLe7uG8PSBm0KK7Ysohye73W8rZtjX1VNf5jfw9qsnC8A6GujA/2','BUYER',1,'2026-12-11 09:55:58'),(19,'amina_okafor','amina_okafor@example.com','$2b$10$iD89wgZbzJbojEpM63up7OrgKFLeM1OVfmhD7HTmwsTnfjf2Dktim','SELLER',1,'2026-12-11 15:33:09'),(20,'arjun_patel','arjun_patel@example.com','$2b$10$4YeL88.QZH4mqIx4twLNKuVl5LuFhLq8mMNWlgCiHsaTHvTHrI5s2','BUYER',1,'2026-12-11 15:33:09'),(21,'daniel_kim','daniel_kim@example.com','$2b$10$Qd4cuYzr4jMpIHP80x8rW.ogeQw7fy.4ffSryBMODsBLwu4hjViPu','SELLER',1,'2026-12-11 15:33:09'),(22,'diego_garcia','diego_garcia@example.com','$2b$10$SjnYoRi9PJP7kSHYHVSgv.mvK5caKvayAUvvtWnklKcCm1y4VQ32m','SELLER',1,'2026-12-11 15:33:09'),(23,'emma_dubois','emma_dubois@example.com','$2b$10$xC1OF0EaYGReMhHpfcPq1.Ramuo6zLYwgT28HVT5n6oz2eAGJXwFq','BUYER',1,'2026-12-11 15:33:09'),(24,'hao_li','hao_li@example.com','$2b$10$bKasfQo.hhVkKPuQXTcGpuVgxj7NIbgMB.1Tc1igkRA3egmbDnf8e','BUYER',1,'2026-12-11 15:33:09'),(25,'jing_liu','jing_liu@example.com','$2b$10$WLtJ/I01uEAyqElPP1HD2.qGLe4qVNC85OoC4mb8nQcr5sENyHnva','SELLER',1,'2026-12-11 15:33:09'),(26,'lina_haddad','lina_haddad@example.com','$2b$10$WisnI423S.yC01SYO0QkG.v97f9mNVFsuj5w230IYWnwepmatoYQy','BUYER',1,'2026-12-11 15:33:09'),(27,'lucas_weber','lucas_weber@example.com','$2b$10$meTZnOKrilPcWQMzRzhBQeFvFHiBDAI8XUsX62OLEma9A/Ss89bcC','BUYER',1,'2026-12-11 15:33:09'),(28,'mateo_silva','mateo_silva@example.com','$2b$10$y7ds489CQU7OyugyiLaAt.6AG.6W1tKLuxLzTnbyOX7c09v46mN12','BUYER',1,'2026-12-11 15:33:09'),(29,'mehedi23','mehedi23@example.com','$2b$10$Oct96ch1CWRQKbfqmIW.OOnWZqiNWvS37Jm16QYt4dBNkDo7tAszu','SELLER',1,'2026-12-11 15:33:09'),(30,'meilin_zhou','meilin_zhou@example.com','$2b$10$fU8DlNaiEmbCwYzKDy83qOZo500cChHZ7hR8lzIfwP4vhsiZ502Uu','BUYER',1,'2026-12-11 15:33:09'),(31,'nina_petrova','nina_petrova@example.com','$2b$10$uPeQkdIHUXETk0we4Zqw/.NDHIgYFbBxzXAUggD8GTTmHsDp0wGxe','BUYER',1,'2026-12-11 15:33:09'),(32,'olivia_martin','olivia_martin@example.com','$2b$10$WE.NgJIoMbnh2wWnVzL/8.RzEMg.13lMlOmW6CkMKncnW7HQcis9e','SELLER',1,'2026-12-11 15:33:09'),(33,'sabbir101','sabbir101@example.com','$2b$10$z1/nWw9k7kk1RoFyarW/D.MeNjI0Zc9c28eKflgS1l3esFGp7Q2Eu','SELLER',1,'2026-12-11 15:33:09'),(34,'sakura_tanaka','sakura_tanaka@example.com','$2b$10$c9OmU95Rtc8Osg335YkF1OpRvuafkOFetb1khk2FgvFiivAnGb8b6','SELLER',1,'2026-12-11 15:33:09'),(35,'tanvir99','tanvir99@example.com','$2b$10$A3w6vUiXTIkIB/nHAUq8T.R.Mjs5erMDfKLWK2KRaSUBrAldx3K/O','SELLER',1,'2026-12-11 15:33:09'),(36,'wei_zhang','wei_zhang@example.com','$2b$10$IxiGwot/pd.F6Kpi38sJcObh16ELAEO.Q7JD6imSbjVRi5jWcJWWG','SELLER',1,'2026-12-11 15:33:09'),(37,'xinyi_wang','xinyi_wang@example.com','$2b$10$eyE.C4uzvVfxPG9Yk5AvluDtp4xDTvUrMclA19UVK8VHbWbwv5hjO','BUYER',1,'2026-12-11 15:33:09'),(38,'yifan_chen','yifan_chen@example.com','$2b$10$okKnquZSaH9nAvACQ/USmOfugCDwwv30cqDExjLxXCBewoTATw.gC','BUYER',1,'2026-12-11 15:33:09'),(39,'makhartondotia','makhar@tondotia.com','$2a$10$tivEZYaGXjQHdw8xD7SFEO24S51xjzlRVpmKbvBPeoaa.7UZNQRny','BUYER',1,'2026-12-14 09:09:39'),(40,'raju','raju@hera.com','$2a$10$5nml/d.6fkPNaEV581EK7uso3YlCHuFxY.pPOHB/wNuMJTZtYSpgG','BUYER',1,'2026-12-14 09:11:39'),(41,'sham','sham@anuradha.com','$2a$10$juR1J7PWqCFDrPxeCUbUzeIRgcqD1tvxopZUuvLoe/kkTA3cwgHvS','BUYER',1,'2026-12-14 09:12:55'),(42,'kachrashet','kachra@shet.com','$2a$10$/5BPUv7dxldR99eDuwV7hOOcw4qcKCN6UzZs1JGqljNloIH10FMvS','BUYER',1,'2026-12-14 09:14:00'),(43,'Sharif','sharif@gmail.com','$2a$10$n0LJGGlzwmXGLWJ786VniujtXUN/tf1Y7ZBO/iVVCWowMzHmry.C6','BUYER',1,'2026-12-14 14:52:12'),(44,'Mahia','mahiasubrina05@gmail.com','$2a$10$Mg/DFsqM.0/.FizYZnpJX.y/KbqURKfXzwxFAHWz9hiNT/MklD1Ti','BUYER',1,'2026-12-15 01:32:44'),(45,'jean','abc@gmail.com','$2a$10$.Yftc1MyP.2A5.VNO0Y3Bur/Z.nByEjsXqe9.X6tJIxs9RUWwHuQG','BUYER',1,'2026-12-15 01:43:27');
/*!40000 ALTER TABLE `identity` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `moderation_action`
--

DROP TABLE IF EXISTS `moderation_action`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `moderation_action` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `report_id` bigint NOT NULL,
  `admin_id` bigint NOT NULL,
  `action_type` varchar(50) NOT NULL,
  `details` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_ma_report` (`report_id`),
  KEY `idx_ma_admin` (`admin_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `moderation_action`
--

LOCK TABLES `moderation_action` WRITE;
/*!40000 ALTER TABLE `moderation_action` DISABLE KEYS */;
/*!40000 ALTER TABLE `moderation_action` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `moderation_report`
--

DROP TABLE IF EXISTS `moderation_report`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `moderation_report` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `reporter_id` bigint NOT NULL,
  `target_type` varchar(50) NOT NULL,
  `target_id` bigint NOT NULL,
  `category` varchar(100) NOT NULL,
  `description` text,
  `evidence_reference` text,
  `status` varchar(30) NOT NULL DEFAULT 'PENDING',
  `assigned_admin_id` bigint DEFAULT NULL,
  `resolution` text,
  `admin_notes` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_mr_status` (`status`),
  KEY `idx_mr_reporter` (`reporter_id`),
  KEY `idx_mr_target` (`target_type`,`target_id`),
  KEY `idx_mr_admin` (`assigned_admin_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `moderation_report`
--

LOCK TABLES `moderation_report` WRITE;
/*!40000 ALTER TABLE `moderation_report` DISABLE KEYS */;
/*!40000 ALTER TABLE `moderation_report` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notification`
--

DROP TABLE IF EXISTS `notification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `recipient_user_id` bigint NOT NULL,
  `type` varchar(40) NOT NULL,
  `title` varchar(120) NOT NULL,
  `message` varchar(2000) NOT NULL,
  `reference_type` varchar(60) DEFAULT NULL,
  `reference_id` varchar(128) DEFAULT NULL,
  `event_id` varchar(128) DEFAULT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT '0',
  `read_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_notification_recipient_event` (`recipient_user_id`,`event_id`),
  KEY `idx_notification_recipient_created` (`recipient_user_id`,`created_at`),
  KEY `idx_notification_recipient_read` (`recipient_user_id`,`is_read`,`created_at`),
  KEY `idx_notification_recipient_type` (`recipient_user_id`,`type`,`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=322 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notification`
--

LOCK TABLES `notification` WRITE;
/*!40000 ALTER TABLE `notification` DISABLE KEYS */;
INSERT INTO `notification` VALUES (1,4,'SYSTEM_ANNOUNCEMENT','Welcome to TetraXchange','Your notification service is working successfully.','SYSTEM',NULL,'58c9b539-f51e-11f1-82a0-e02be96b96f2',1,'2026-12-11 12:55:20','2026-12-11 12:50:11'),(2,1,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(3,4,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',1,'2026-12-15 08:59:57','2026-12-13 18:06:50'),(4,7,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',1,'2026-12-15 09:50:47','2026-12-13 18:06:50'),(5,10,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(6,11,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(7,12,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(8,14,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(9,17,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(10,18,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(11,20,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(12,21,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(13,22,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(14,24,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(15,25,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(16,31,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(17,32,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #4 starts at 2026-12-14 01:10:00 UTC','AUCTION','4','auction-scheduled:4',0,NULL,'2026-12-13 18:06:50'),(33,6,'SYSTEM_ANNOUNCEMENT','Auction request decision','Approved. Auction #4 starts at 2026-12-14T01:10 UTC.','AUCTION_REQUEST','1','auction-request:1',1,'2026-12-15 09:04:14','2026-12-13 18:06:51'),(34,1,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(35,4,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',1,'2026-12-15 08:59:57','2026-12-14 01:17:24'),(36,7,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',1,'2026-12-15 09:50:49','2026-12-14 01:17:24'),(37,10,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(38,11,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(39,12,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(40,14,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(41,17,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(42,18,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(43,20,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(44,21,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(45,22,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(46,24,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(47,25,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(48,31,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(49,32,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(50,33,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(51,34,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(52,35,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(53,36,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #5 starts at 2026-12-14 01:19:00 UTC','AUCTION','5','auction-scheduled:5',0,NULL,'2026-12-14 01:17:24'),(65,6,'SYSTEM_ANNOUNCEMENT','Auction request decision','Approved. Auction #5 starts at 2026-12-14T01:19 UTC.','AUCTION_REQUEST','2','auction-request:2',1,'2026-12-15 09:04:14','2026-12-14 01:17:24'),(66,1,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(67,4,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',1,'2026-12-15 08:59:57','2026-12-14 01:28:21'),(68,7,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',1,'2026-12-15 09:50:50','2026-12-14 01:28:21'),(69,10,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(70,11,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(71,12,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(72,14,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(73,17,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(74,18,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(75,20,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(76,21,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(77,22,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(78,24,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(79,25,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(80,31,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(81,32,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(82,33,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(83,34,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(84,35,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(85,36,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #6 starts at 2026-12-14 01:29:29 UTC','AUCTION','6','auction-scheduled:6',0,NULL,'2026-12-14 01:28:21'),(97,6,'SYSTEM_ANNOUNCEMENT','Auction request decision','Approved. Auction #6 starts at 2026-12-14T01:29:29 UTC.','AUCTION_REQUEST','4','auction-request:4',1,'2026-12-15 09:04:14','2026-12-14 01:28:21'),(98,1,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(99,4,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',1,'2026-12-15 08:59:57','2026-12-14 02:16:33'),(100,7,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',1,'2026-12-15 09:50:53','2026-12-14 02:16:33'),(101,10,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(102,11,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(103,12,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(104,14,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(105,17,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(106,18,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(107,20,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(108,21,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(109,22,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(110,24,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(111,25,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(112,31,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(113,32,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(114,33,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(115,34,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(116,35,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(117,36,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #7 starts at 2026-12-14 02:18:16 UTC','AUCTION','7','auction-scheduled:7',0,NULL,'2026-12-14 02:16:33'),(129,6,'SYSTEM_ANNOUNCEMENT','Auction request decision','Approved. Auction #7 starts at 2026-12-14T02:18:16 UTC.','AUCTION_REQUEST','3','auction-request:3',1,'2026-12-15 09:04:14','2026-12-14 02:16:33'),(130,1,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(131,4,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',1,'2026-12-15 08:59:57','2026-12-14 06:53:10'),(132,7,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',1,'2026-12-15 09:50:54','2026-12-14 06:53:10'),(133,10,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(134,11,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(135,12,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(136,14,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(137,17,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(138,18,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(139,20,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(140,21,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(141,22,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(142,24,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(143,25,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(144,31,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(145,32,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(146,33,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(147,34,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(148,35,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(149,36,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(150,37,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #8 starts at 2026-12-14 06:55:00 UTC','AUCTION','8','auction-scheduled:8',0,NULL,'2026-12-14 06:53:10'),(161,6,'SYSTEM_ANNOUNCEMENT','Auction request decision','Approved. Auction #8 starts at 2026-12-14T06:55 UTC.','AUCTION_REQUEST','5','auction-request:5',1,'2026-12-15 09:04:14','2026-12-14 06:53:10'),(162,1,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(163,4,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',1,'2026-12-15 08:59:57','2026-12-14 07:19:55'),(164,7,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',1,'2026-12-15 09:50:56','2026-12-14 07:19:55'),(165,10,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(166,11,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(167,12,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(168,14,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(169,17,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(170,18,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(171,20,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(172,21,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(173,22,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(174,24,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(175,25,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(176,31,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(177,32,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(178,33,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(179,34,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(180,35,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(181,36,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(182,37,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #9 starts at 2026-12-14 07:20:39 UTC','AUCTION','9','auction-scheduled:9',0,NULL,'2026-12-14 07:19:55'),(193,6,'SYSTEM_ANNOUNCEMENT','Auction request decision','Approved. Auction #9 starts at 2026-12-14T07:20:39 UTC.','AUCTION_REQUEST','6','auction-request:6',1,'2026-12-15 09:04:14','2026-12-14 07:19:55'),(194,1,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(195,4,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',1,'2026-12-15 08:59:57','2026-12-14 08:33:42'),(196,7,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',1,'2026-12-15 09:50:58','2026-12-14 08:33:42'),(197,10,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(198,11,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(199,12,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(200,14,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(201,17,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(202,18,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(203,20,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(204,21,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(205,22,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(206,24,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(207,25,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(208,31,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(209,32,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(210,33,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(211,34,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(212,35,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(213,36,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(214,37,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #10 starts at 2026-12-14 08:36:23 UTC','AUCTION','10','auction-scheduled:10',0,NULL,'2026-12-14 08:33:42'),(225,6,'SYSTEM_ANNOUNCEMENT','Auction request decision','Approved. Auction #10 starts at 2026-12-14T08:36:23 UTC.','AUCTION_REQUEST','7','auction-request:7',1,'2026-12-15 09:04:14','2026-12-14 08:33:42'),(226,1,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(227,4,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',1,'2026-12-15 08:59:57','2026-12-14 08:45:54'),(228,7,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',1,'2026-12-15 09:50:59','2026-12-14 08:45:54'),(229,10,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(230,11,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(231,12,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(232,14,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(233,17,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(234,18,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(235,20,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(236,21,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(237,22,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(238,24,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(239,25,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(240,31,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(241,32,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(242,33,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(243,34,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(244,35,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(245,36,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(246,37,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #11 starts at 2026-12-14 08:48:27 UTC','AUCTION','11','auction-scheduled:11',0,NULL,'2026-12-14 08:45:54'),(257,6,'SYSTEM_ANNOUNCEMENT','Auction request decision','Approved. Auction #11 starts at 2026-12-14T08:48:27 UTC.','AUCTION_REQUEST','8','auction-request:8',1,'2026-12-15 09:04:14','2026-12-14 08:45:54'),(258,1,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(259,4,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',1,'2026-12-15 08:59:57','2026-12-14 08:52:14'),(260,7,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',1,'2026-12-15 09:51:01','2026-12-14 08:52:14'),(261,10,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(262,11,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(263,12,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(264,14,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(265,17,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(266,18,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(267,20,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(268,21,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(269,22,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(270,24,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(271,25,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(272,31,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(273,32,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(274,33,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(275,34,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(276,35,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(277,36,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(278,37,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #12 starts at 2026-12-14 08:58:54 UTC','AUCTION','12','auction-scheduled:12',0,NULL,'2026-12-14 08:52:14'),(289,6,'SYSTEM_ANNOUNCEMENT','Auction request decision','Approved. Auction #12 starts at 2026-12-14T08:58:54 UTC.','AUCTION_REQUEST','9','auction-request:9',1,'2026-12-15 09:04:14','2026-12-14 08:52:14'),(290,1,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(291,4,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',1,'2026-12-15 08:59:57','2026-12-14 16:01:02'),(292,7,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',1,'2026-12-15 09:51:03','2026-12-14 16:01:02'),(293,10,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(294,11,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(295,12,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(296,14,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(297,17,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(298,18,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(299,20,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(300,21,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(301,22,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(302,24,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(303,25,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(304,31,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(305,32,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(306,33,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(307,34,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(308,35,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(309,36,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(310,37,'SYSTEM_ANNOUNCEMENT','Auction scheduled','Auction #13 starts at 2026-12-14 16:06:31 UTC','AUCTION','13','auction-scheduled:13',0,NULL,'2026-12-14 16:01:02'),(321,6,'SYSTEM_ANNOUNCEMENT','Auction request decision','Approved. Auction #13 starts at 2026-12-14T16:06:31 UTC.','AUCTION_REQUEST','10','auction-request:10',1,'2026-12-15 09:04:14','2026-12-14 16:01:02');
/*!40000 ALTER TABLE `notification` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_tracking_event`
--

DROP TABLE IF EXISTS `order_tracking_event`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_tracking_event` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `status` varchar(32) NOT NULL,
  `recorded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_tracking_order` (`order_id`,`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_tracking_event`
--

LOCK TABLES `order_tracking_event` WRITE;
/*!40000 ALTER TABLE `order_tracking_event` DISABLE KEYS */;
INSERT INTO `order_tracking_event` VALUES (1,11,'PENDING','2026-12-12 09:28:33'),(2,11,'PROCESSING','2026-12-12 09:28:58'),(3,11,'SHIPPED','2026-12-12 09:29:28'),(4,11,'COMPLETED','2026-12-12 11:49:30'),(5,12,'PENDING','2026-12-12 14:08:44'),(6,12,'PROCESSING','2026-12-12 14:09:25'),(7,12,'SHIPPED','2026-12-12 14:09:31'),(8,12,'COMPLETED','2026-12-12 14:09:38'),(9,13,'PENDING','2026-12-14 10:53:04'),(10,14,'PENDING','2026-12-14 11:15:29'),(11,15,'PENDING','2026-12-14 11:16:50'),(12,16,'PENDING','2026-12-15 00:11:58');
/*!40000 ALTER TABLE `order_tracking_event` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `trade_id` bigint DEFAULT NULL,
  `product_id` bigint NOT NULL,
  `buyer_id` bigint NOT NULL,
  `seller_id` bigint NOT NULL,
  `total_price` decimal(12,2) NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'PENDING',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delivery_address` varchar(1024) DEFAULT NULL,
  `auction_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_orders_trade_id` (`trade_id`),
  UNIQUE KEY `uq_order_auction` (`auction_id`),
  KEY `idx_orders_product_id` (`product_id`),
  KEY `idx_orders_buyer_id` (`buyer_id`),
  KEY `idx_orders_seller_id` (`seller_id`),
  KEY `idx_orders_status` (`status`),
  CONSTRAINT `chk_orders_participants` CHECK ((`buyer_id` <> `seller_id`)),
  CONSTRAINT `chk_orders_price` CHECK ((`total_price` >= 0)),
  CONSTRAINT `chk_orders_status` CHECK ((`status` in (_utf8mb4'PENDING',_utf8mb4'PROCESSING',_utf8mb4'SHIPPED',_utf8mb4'COMPLETED',_utf8mb4'CANCELLED')))
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,NULL,50,4,6,59.00,'COMPLETED','2026-12-09 18:37:23','2026-12-10 03:31:40',NULL,NULL),(2,NULL,47,4,5,399.00,'COMPLETED','2026-12-09 19:49:15','2026-12-09 20:03:46',NULL,NULL),(3,NULL,50,5,6,59.00,'COMPLETED','2026-12-09 20:04:59','2026-12-09 20:06:46',NULL,NULL),(4,NULL,46,4,6,49.00,'COMPLETED','2026-12-10 11:50:25','2026-12-10 11:53:13',NULL,NULL),(5,NULL,51,4,5,100.00,'COMPLETED','2026-12-11 14:45:51','2026-12-11 14:48:03',NULL,NULL),(6,NULL,218,4,29,49.00,'CANCELLED','2026-12-11 16:06:04','2026-12-11 16:06:37',NULL,NULL),(7,NULL,34,4,6,59.00,'COMPLETED','2026-12-11 16:08:47','2026-12-11 16:09:59',NULL,NULL),(11,NULL,44,4,6,119.00,'COMPLETED','2026-12-12 09:28:33','2026-12-12 11:49:30','Md Mahamudul Hasan, 01608284740, Chittagong,Bangladesh, huangdao, Chittagong, Shandong, 4360, Bangladesh',NULL),(12,NULL,16,4,6,49.00,'COMPLETED','2026-12-12 14:08:44','2026-12-12 14:09:38','Md Mahamudul Hasan, 01608284740, Chittagong,Bangladesh, huangdao, Chittagong, Shandong, 4360, Bangladesh',NULL),(13,NULL,48,4,6,374.13,'PENDING','2026-12-14 10:53:04','2026-12-14 10:53:04','Md Mahamudul Hasan, 01608284740, Chittagong,Bangladesh, huangdao, Chittagong, Shandong, 4360, Bangladesh',7),(14,NULL,49,4,5,204.00,'PENDING','2026-12-14 11:15:29','2026-12-14 11:15:29','Md Mahamudul Hasan, 01608284740, Chittagong,Bangladesh, huangdao, Chittagong, Shandong, 4360, Bangladesh',2),(15,NULL,46,4,6,85.11,'PENDING','2026-12-14 11:16:50','2026-12-14 11:16:50','Md Mahamudul Hasan, 01608284740, Chittagong,Bangladesh, huangdao, Chittagong, Shandong, 4360, Bangladesh',6),(16,NULL,24,4,6,79.22,'PENDING','2026-12-15 00:11:58','2026-12-15 00:11:58','Md Mahamudul Hasan, 01608284740, Chittagong,Bangladesh, huangdao, Chittagong, Shandong, 4360, Bangladesh',13);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product`
--

DROP TABLE IF EXISTS `product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `seller_id` bigint NOT NULL,
  `name` varchar(150) NOT NULL,
  `description` varchar(2000) DEFAULT NULL,
  `category` varchar(80) NOT NULL,
  `price` decimal(12,2) NOT NULL,
  `stock` int NOT NULL DEFAULT '0',
  `image_id` varchar(40) DEFAULT NULL,
  `listing_status` varchar(20) NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`id`),
  KEY `idx_product_seller` (`seller_id`),
  KEY `idx_product_category` (`category`),
  KEY `idx_product_listing_status` (`listing_status`),
  CONSTRAINT `chk_product_price` CHECK ((`price` >= 0)),
  CONSTRAINT `chk_product_stock` CHECK ((`stock` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=242 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product`
--

LOCK TABLES `product` WRITE;
/*!40000 ALTER TABLE `product` DISABLE KEYS */;
INSERT INTO `product` VALUES (2,5,'ASUS Webcam C3','ASUS Webcam C3 is compatible with PC, Mac, and Chrome OS. It’s the ideal solution for video conferencing, video calls or eLearning. Enjoy sharper, smoother video streaming and crystal-clear audio with ASUS Webcam.','Accessories',59.00,40,'7bddd980-1e29-46ce-bbc5-dd37a99e85e1.jpg','ACTIVE'),(3,5,'13-inch Laptop','Compact laptop for studying, programming and everyday productivity.','Electronics',1899.00,2,'ba1b8e57-3c1a-4acf-98a9-53659f983d63.jpg','ACTIVE'),(4,6,'64 GB Android Phone','Android smartphone with 64 GB internal storage.','Electronics',599.00,3,'3871ac0c-d62f-4adb-8632-73d2b8702bd5.jpg','ACTIVE'),(5,5,'USB-C Tablet','Portable touchscreen tablet for reading and entertainment.','Electronics',799.00,2,'5415a700-05ce-4909-bd43-5e9f9277e6bd.jpg','ACTIVE'),(6,6,'Bluetooth Headphones','Wireless over-ear headphones for music and travel.','Electronics',129.00,5,'97aeaeb3-f91d-4ab4-89eb-b73a8a05911d.jpg','ACTIVE'),(7,5,'Handheld Game Console','Portable gaming console for everyday entertainment.','Electronics',899.00,2,'8ac6c49f-a2c1-469c-a8dc-8daca81b73fd.jpg','ACTIVE'),(8,6,'Wireless Game Controller','Ergonomic wireless controller for gaming.','Electronics',119.00,4,'a8a94f22-b846-4347-aa72-3f6973c10495.jpg','ACTIVE'),(9,5,'Racing Wheel and Pedals','Steering wheel and pedal set for racing simulation games.','Electronics',459.00,1,'1df52062-3bf1-45cd-9029-bf5b58fe89ed.jpg','ACTIVE'),(10,6,'Gaming Headset with Boom Mic','Gaming headset with microphone for multiplayer communication.','Electronics',159.00,3,'17598b52-d8e7-4ff1-b556-a7dd3016eda5.jpg','ACTIVE'),(11,5,'Mirrorless Camera Body','Compact mirrorless camera for photography enthusiasts.','Electronics',2399.00,1,'b42ce0e2-4b91-4554-bd7f-d87d35e8449b.jpg','ACTIVE'),(12,6,'50mm Prime Lens','Prime camera lens for portraits and everyday photography.','Electronics',699.00,2,'efbcd646-44fa-43d9-b1c3-ffd1e67711ad.jpg','ACTIVE'),(13,6,'LED Video Light Panel','Portable LED lighting panel for photography and video production.','Electronics',149.00,4,'c902a236-ea90-4e5a-ae49-359948ff3eb5.jpg','ACTIVE'),(14,5,'Canvas High-Top Sneakers','Casual canvas high-top shoes for everyday wear.','Fashion',119.00,3,'4bc7efc8-3158-4870-87b5-58722c94fa39.jpg','ACTIVE'),(15,6,'Wool Blend Winter Coat','Warm wool-blend coat suitable for colder weather.','Fashion',249.00,2,'c5c27cf8-1fbc-4fbd-aa0f-914cb1f0aaa9.jpg','ACTIVE'),(16,6,'Children\'s Raincoat','Lightweight raincoat designed for children.','Fashion',49.00,4,'1488085f-9a43-4e8c-bd7e-b1b204117c15.jpg','ACTIVE'),(17,5,'Wooden Bedside Table','Compact wooden bedside table for bedroom storage.','Home & Living',159.00,2,'a210bdb4-0221-47be-895b-fd6b21f8be51.jpg','ACTIVE'),(18,6,'Two-Shelf Bookcase','Two-shelf storage unit for books and decorations.','Home & Living',199.00,2,'574b7c7c-2210-4b30-b7c5-0af4f0ecf31d.jpg','ACTIVE'),(19,5,'Ceramic Dinnerware Set','Ceramic plates and bowls for everyday dining.','Home & Living',129.00,3,'769829a7-5697-43f0-83b4-b0d49121e79e.jpg','ACTIVE'),(20,6,'Round Wall Mirror','Decorative round mirror for bedrooms and living spaces.','Home & Living',79.00,4,'6116f4de-052e-4742-aa2a-8f0a8fd45498.jpg','ACTIVE'),(21,5,'Compact Rice Cooker','Compact rice cooker for students and small households.','Home & Living',119.00,3,'a7131ce5-5a9b-4374-9902-4fa615257571.jpg','ACTIVE'),(22,6,'Two-Slice Toaster','Compact kitchen toaster for breakfast preparation.','Home & Living',69.00,3,'9d5accca-5fe9-4fee-aafb-e6af3b823eb2.jpg','ACTIVE'),(23,5,'Oscillating Desk Fan','Desktop fan suitable for bedrooms and study areas.','Home & Living',79.00,4,'a7615672-539e-406e-84a7-7cf599cbaa1e.jpg','ACTIVE'),(24,6,'Handheld Garment Steamer','Portable garment steamer for everyday clothing care.','Home & Living',99.00,1,'fb9ba5c6-d9dd-44c2-80a8-16851410e2df.jpg','ACTIVE'),(25,5,'Padded Play Mat','Soft padded mat suitable for indoor play areas.','Home & Living',89.00,2,'1705ee4c-518b-4f2e-920c-1e955a21c2b9.jpg','ACTIVE'),(26,5,'Intro to Java Programming','Educational programming book for students learning Java.','Books & Education',49.00,5,'7f35aac4-fc4b-4855-a168-e45ae52c0b68.jpg','ACTIVE'),(27,6,'Beginner Japanese Textbook Set','Textbook set for beginner-level Japanese language study.','Books & Education',89.00,3,'7090339b-a6b5-4f77-8d83-e9af7afc2322.jpg','ACTIVE'),(28,5,'Vintage Baking Cookbook','Cookbook featuring traditional baking recipes and techniques.','Books & Education',39.00,2,'8597add9-1b88-4e3c-b5e2-7170c9494810.jpg','ACTIVE'),(29,6,'Children\'s Picture Book Bundle','Collection of illustrated books for young readers.','Books & Education',59.00,4,'cc597a99-95e9-46ba-b605-0abaf79c7300.jpg','ACTIVE'),(30,6,'Kids\' Drawing Easel','Drawing easel suitable for creative learning activities.','Books & Education',129.00,2,'f2aba8ef-1225-40d9-8d1b-19615c4566ae.jpg','ACTIVE'),(31,5,'Adjustable Dumbbell Pair','Adjustable dumbbell set for home strength training.','Sports & Outdoors',299.00,2,'ca1c078a-7226-4f8b-8e4c-de12a052fcbe.jpg','ACTIVE'),(32,6,'Six-Millimeter Yoga Mat','Exercise mat for yoga, stretching and floor workouts.','Sports & Outdoors',49.00,5,'ae1b01c6-151a-494f-9de0-a65f20cc57ae.jpg','ACTIVE'),(33,5,'Tennis Racket with Cover','Tennis racket with a protective carrying cover.','Sports & Outdoors',159.00,3,'1b398c17-5eff-4b15-bc36-39f3a07ed6fd.jpg','ACTIVE'),(34,6,'Size 5 Football','Standard size five football for recreational sports.','Sports & Outdoors',59.00,6,'c23c969a-5d9f-42e8-aa4a-f6b0560c0572.jpg','ACTIVE'),(35,5,'City Commuter Bicycle','City bicycle for daily commuting and university travel.','Sports & Outdoors',599.00,2,'15c3cfae-0f23-443e-a58c-18d1441ed7ed.jpg','ACTIVE'),(36,6,'Folding Bicycle','Compact folding bicycle for urban transportation.','Sports & Outdoors',799.00,1,'9481c1e8-2e42-4e7a-86d4-aa5fa6cc0efb.jpg','ACTIVE'),(37,5,'Padded Camera Sling','Protective camera sling bag with padded compartments.','Accessories',89.00,3,'7a93e205-22c7-458c-93b6-93a9d4057bb9.jpg','ACTIVE'),(38,5,'Small Carry-On Suitcase','Compact rolling suitcase suitable for short trips.','Accessories',179.00,3,'490fcae9-e867-4087-aa90-2743dac57e39.jpg','ACTIVE'),(39,6,'Water-Resistant Daypack','Practical daypack for university, commuting and travel.','Accessories',89.00,5,'e3b8b041-2aa9-4a45-97d4-a1bcbf2ef757.jpg','ACTIVE'),(40,5,'Rear Bicycle Pannier','Rear bicycle storage bag for carrying essentials.','Accessories',79.00,4,'ccad4079-525b-4f62-afd4-a14de6600038.jpg','ACTIVE'),(41,6,'Floor Bicycle Pump','Floor-standing pump for bicycle tire maintenance.','Accessories',49.00,3,'7d56c7e6-26de-4452-a650-835cb9f73cf0.jpg','ACTIVE'),(42,5,'Wooden Train Track Set','Wooden railway toy set for imaginative play.','Other',99.00,3,'507d2b69-4c1f-45e7-98d9-701c2b5db500.jpg','ACTIVE'),(43,5,'Cordless Drill Kit','Cordless drill kit for household DIY projects.','Other',249.00,2,'f4450eb4-a54f-4572-9d1b-2edbc26c8328.jpg','ACTIVE'),(44,6,'Socket Wrench Set','Socket wrench collection for household maintenance.','Other',119.00,3,'0185d26f-56b9-4c0f-bef3-8fde3444d97c.jpg','ACTIVE'),(45,5,'Folding Workbench','Portable folding workbench for small DIY projects.','Other',199.00,1,'d0211c13-b372-46c5-a57e-98c34d0bd394.jpg','ACTIVE'),(46,6,'Precision Screwdriver Kit','Precision screwdriver set for electronics and small repairs.','Other',49.00,4,'192e227d-565c-4ec0-9d76-e366206c5d40.jpg','ACTIVE'),(47,5,'Full-Size Acoustic Guitar','Full-size acoustic guitar for practice and learning.','Other',399.00,2,'6b5dd5ba-1821-47f3-96d8-f03105b9a27b.jpg','ACTIVE'),(48,6,'49-Key MIDI Controller','MIDI keyboard controller for digital music production.','Other',499.00,0,'5a8366af-71f2-4f11-8aa6-864242dcf937.jpg','ACTIVE'),(49,5,'Portable Practice Amplifier','Compact amplifier for musical instrument practice.','Other',199.00,1,'725093b8-d780-4712-965e-fd746a6e542d.jpg','ACTIVE'),(50,6,'Adjustable Music Stand','Height-adjustable stand for sheet music and practice.','Other',59.00,4,'9c25ff34-16c0-48b6-a754-cb04323eb463.jpg','ACTIVE'),(51,5,'Integration Test Product','Temporary product for COD workflow integration testing.','Other',100.00,10,NULL,'ACTIVE'),(52,13,'35mm Film Point-and-Shoot','Demo listing (illustrative image). Fair condition. Flash and film advance tested without film. Cosmetic marks on the shell.','Photography',48.00,1,'58d152e2-eef1-4f45-962f-89e9601ef710.jpg','ACTIVE'),(53,13,'Adjustable Pipe Wrench','Demo listing (illustrative image). Good condition. Jaw adjustment turns smoothly. Grip shows wear.','Tools & DIY',15.00,1,'a53cac97-dee1-4336-a135-219e6c3613fd.jpg','ACTIVE'),(54,13,'Bar-End Bicycle Mirror','Demo listing (illustrative image). Good condition. Glass is clear and angle adjustment holds.','Bicycles',12.00,1,'f542346c-db24-49ad-a1b8-3423423e026c.jpg','ACTIVE'),(55,13,'Compact Rice Cooker','Demo listing (illustrative image). Good condition. Cook and keep-warm functions tested. Light wear on the removable pot.','Appliances',26.00,1,'54f592e8-374e-412b-9fd7-da578c9f00e9.jpg','ACTIVE'),(56,13,'Console Vertical Stand','Demo listing (illustrative image). Good condition. Plastic stand with mounting screw. Check fit before buying.','Gaming',10.00,1,'cb39f36e-f682-47a6-ab0b-7936812e7a30.jpg','ACTIVE'),(57,13,'Denim Jacket','Demo listing (illustrative image). Good condition. Unisex size M with working buttons. Light fading at the cuffs.','Fashion',22.00,1,'88002c5f-3dff-49b5-9d13-25276aca9705.jpg','ACTIVE'),(58,13,'Glass Storage Jar Set','Demo listing (illustrative image). Good condition. Six glass jars with lids. Seals are intact.','Home & Living',16.00,1,'1feef599-beac-49fe-8010-c7a0f4443e77.jpg','ACTIVE'),(59,13,'Graphic Novel Volume Set','Demo listing (illustrative image). Good condition. Three volumes from one series. Slight wear on the spine edges.','Books',22.00,1,'512d4e28-32dc-45c3-b104-f33006ab47c3.jpg','ACTIVE'),(60,13,'Graphing Calculator','Demo listing (illustrative image). Good condition. Keys and screen tested. Sliding cover included.','Electronics',38.00,1,'fd5c94be-a79b-4e2a-9cd1-725623144864.jpg','ACTIVE'),(61,13,'Jump Rope with Bearings','Demo listing (illustrative image). Like new condition. Adjustable cable length and smooth-spinning handles.','Sports',9.00,1,'5a84815c-b21e-4757-a322-f6442aac4d5e.jpg','ACTIVE'),(62,13,'Polarized Sunglasses','Demo listing (illustrative image). Good condition. Dark frames and a soft pouch. Lenses have light handling marks.','Fashion',16.00,1,'675f66ca-60ef-4974-8ea3-9bbe68971d43.jpg','ACTIVE'),(63,13,'Portable Practice Amplifier','Demo listing (illustrative image). Good condition. Input, gain, and volume tested. Power adapter included.','Music',37.00,1,'6c2e0ad5-e55f-4b42-9cd8-e4999280515a.jpg','ACTIVE'),(64,13,'Practice Drum Pad','Demo listing (illustrative image). Good condition. Rubber pad in good shape with mild stick marks.','Music',17.00,1,'338b803c-27c3-4083-ab19-2bc79cd2139b.jpg','ACTIVE'),(65,13,'Racing Wheel and Pedals','Demo listing (illustrative image). Fair condition. Wheel, pedals, and desk clamp included. Rubber on the wheel grip shows wear.','Gaming',65.00,1,'0b606eb0-8929-4d59-9033-de72170efaae.jpg','ACTIVE'),(66,13,'Self-Inflating Camping Mat','Demo listing (illustrative image). Good condition. Valve seals properly. Roll straps and pouch included.','Garden & Outdoor',26.00,1,'1492b9eb-fcd5-432d-836c-8b70fc3e196c.jpg','ACTIVE'),(67,13,'Tennis Racket with Cover','Demo listing (illustrative image). Good condition. Strings are intact. The grip is worn and could use a new overgrip.','Sports',25.00,1,'68b7ce3d-66d1-45d9-a946-5203aee5c856.jpg','ACTIVE'),(68,13,'Toy Kitchen Play Set','Demo listing (illustrative image). Good condition. Doors and knobs move. Local pickup.','Baby & Kids',33.00,1,'562eb91f-cec9-4988-ae73-4117368b4adc.jpg','ACTIVE'),(69,13,'Travel Steam Iron','Demo listing (illustrative image). Good condition. Heats normally. Folding handle and steam button work.','Appliances',16.00,1,'b3261f0e-a5c1-4601-85e6-75b003ead9c1.jpg','ACTIVE'),(70,13,'Two-Player Abstract Strategy Game','Demo listing (illustrative image). Good condition. Board and pieces counted. Thin crease on one box corner.','Games',17.00,1,'6bcc2a9a-9f25-4768-8e69-4527c3e8ee9a.jpg','ACTIVE'),(71,15,'Adjustable Music Stand','Demo listing (illustrative image). Good condition. Tripod base folds and height clamp holds. Small chip in the black finish.','Music',13.00,1,'fc333c3d-e857-4863-8841-1e61cf738345.jpg','ACTIVE'),(72,15,'Badminton Racket Set','Demo listing (illustrative image). Good condition. Two rackets with intact strings and worn grips. One carry sleeve included.','Sports',27.00,1,'02e2940d-e1ee-4905-9378-ff1eeb3bd395.jpg','ACTIVE'),(73,15,'Classic Domino Set','Demo listing (illustrative image). Good condition. Double-six set with 28 tiles. Carry box slides closed.','Games',8.00,1,'3a90bc89-cafd-47b3-b889-e9759381e818.jpg','ACTIVE'),(74,15,'Clip-On Music Stand Light','Demo listing (illustrative image). Like new condition. Two brightness levels and secure clip. USB lead included.','Music',11.00,1,'7b987671-44ce-4de3-a9bc-ce1313090584.jpg','ACTIVE'),(75,15,'Compact Gaming Soundbar','Demo listing (illustrative image). Good condition. USB-powered speaker with intact audio cable. Volume dial tested.','Gaming',23.00,1,'e18bbbba-e848-4793-b022-e24777ae60d3.jpg','ACTIVE'),(76,15,'Foldable Exercise Step','Demo listing (illustrative image). Good condition. Includes two height risers. Platform has light cosmetic wear.','Sports',21.00,1,'c4b0a240-62c1-4e74-8afb-bdc45e96c118.jpg','ACTIVE'),(77,15,'Gaming Headset with Boom Mic','Demo listing (illustrative image). Like new condition. Mic and audio tested. Includes the detachable 3.5 mm cable.','Gaming',18.00,1,'d428ba10-586e-4857-a46c-90f05a799d51.jpg','ACTIVE'),(78,15,'Illustrated Field Guide to Birds','Demo listing (illustrative image). Fair condition. Pocket reference with a creased cover and intact plates.','Books',13.00,1,'a268743b-7ecf-47d3-a5f3-294df7ccc832.jpg','ACTIVE'),(79,15,'Kids\' Musical Instrument Bundle','Demo listing (illustrative image). Good condition. Includes a tambourine, shaker pair, and small drum.','Baby & Kids',16.00,1,'5553ab53-b17b-42b9-8668-5f8c22d0439e.jpg','ACTIVE'),(80,15,'Outdoor Solar String Lights','Demo listing (illustrative image). Fair condition. Charges in daylight. One clear bulb cover is missing.','Garden & Outdoor',15.00,1,'1f99fab9-d9f7-4480-a346-74d9e7b9903f.jpg','ACTIVE'),(81,15,'Road Bicycle Wheelset','Demo listing (illustrative image). Fair condition. Two 700c wheels. Rims show wear and should be inspected before use.','Bicycles',90.00,1,'b2d68469-88c7-48e9-ba05-0c964100f294.jpg','ACTIVE'),(82,15,'Single-Burner Hot Plate','Demo listing (illustrative image). Good condition. Heat dial and indicator light work. Surface has typical scuffs.','Appliances',19.00,1,'ec12de16-8583-4f42-b280-5f80d39515c0.jpg','ACTIVE'),(83,15,'Size 5 Football','Demo listing (illustrative image). Fair condition. Holds air after inflation. Panel graphics are scuffed. Pump sold separately.','Sports',12.00,1,'6d21e7ef-b876-4a0e-9d6c-2f85264f249b.jpg','ACTIVE'),(84,15,'Small Bamboo Side Table','Demo listing (illustrative image). Good condition. Stable tabletop and open lower shelf. A few light marks from use.','Home & Living',24.00,1,'c5f9d2d0-eeea-4ac7-9467-2561bd8c5039.jpg','ACTIVE'),(85,15,'Storage Organizer for Small Parts','Demo listing (illustrative image). Like new condition. Removable compartments and secure lid latches.','Tools & DIY',11.00,1,'b26a6457-c00f-4f06-a60f-9785540a3b69.jpg','ACTIVE'),(86,15,'Studio Backdrop Stand','Demo listing (illustrative image). Good condition. Crossbar, two stands, and carry bag. Light scuffs on the feet.','Photography',35.00,1,'8e7fe19f-8fa8-4ce0-9a6c-5dc7dcda7d94.jpg','ACTIVE'),(87,15,'Travel Duffel Bag','Demo listing (illustrative image). Good condition. 35 L with a separate shoe pocket. Shoulder strap included.','Fashion',26.00,1,'e86ecf83-4fb5-4ce6-8f60-40036f1f2b25.jpg','ACTIVE'),(88,15,'Two-Slice Toaster','Demo listing (illustrative image). Good condition. Both slots heat. Timer releases normally. Removable crumb tray included.','Appliances',16.00,1,'752e70b3-7f4c-4825-9d47-a2939d3c0818.jpg','ACTIVE'),(89,15,'USB Numeric Keypad','Demo listing (illustrative image). Like new condition. Wired 19-key pad with a working Num Lock indicator.','Electronics',8.00,1,'7981a54d-d09d-4096-adb0-a248ff9e064f.jpg','ACTIVE'),(90,16,'49-Key MIDI Controller','Demo listing (illustrative image). Good condition. All keys register over USB. One pad shows surface wear. USB cable included.','Music',55.00,1,'4be920e0-216c-49b7-8ed7-dcb30958e69c.jpg','ACTIVE'),(91,16,'Analog Wristwatch','Demo listing (illustrative image). Fair condition. Runs with a new battery. Crystal has a shallow scratch.','Fashion',24.00,1,'a9786758-681b-4898-bb73-9a530958e9d1.jpg','ACTIVE'),(92,16,'Bicycle Rear Cargo Rack','Demo listing (illustrative image). Good condition. Mounting stays and bolts included. Check frame compatibility.','Bicycles',22.00,1,'2b52b708-0976-4f92-a475-06bf2aaebd61.jpg','ACTIVE'),(93,16,'Compact Slow Cooker','Demo listing (illustrative image). Good condition. Low and high settings tested. Removable crock and lid included.','Appliances',24.00,1,'cda32341-cc24-4717-8f76-ecfa933138b7.jpg','ACTIVE'),(94,16,'Cushioned Kneeling Pad','Demo listing (illustrative image). Good condition. Foam pad with carry handle. Minor compression in the center.','Garden & Outdoor',8.00,1,'e8432fe7-8a45-4d75-b0d4-c29ef8326bfc.jpg','ACTIVE'),(95,16,'Digital Sports Stopwatch','Demo listing (illustrative image). Good condition. Lap and split buttons tested. Wrist lanyard included.','Sports',8.00,1,'2ae87915-763a-4111-a44b-a0b7f74558df.jpg','ACTIVE'),(96,16,'Digital Voice Recorder','Demo listing (illustrative image). Good condition. Records to internal memory. Battery cover has minor scratches.','Electronics',17.00,1,'15f35b56-b209-4e9f-8f06-e60a3ec04fb8.jpg','ACTIVE'),(97,16,'Folding Desk','Demo listing (illustrative image). Good condition. Compact folding desk with a 90 × 50 cm top. Small scratch on one edge.','Home & Living',45.00,1,'8aa35934-e153-4604-9f05-a5ded12bc1e1.jpg','ACTIVE'),(98,16,'Gaming Capture Adapter','Demo listing (illustrative image). Good condition. Tested with 1080p HDMI input. USB cable included.','Gaming',27.00,1,'464a409b-6b21-4a3c-9e1b-bf8db6bb5b2b.jpg','ACTIVE'),(99,16,'Kids\' Drawing Easel','Demo listing (illustrative image). Fair condition. Chalkboard and whiteboard sides. Faint marks remain on the whiteboard. Local pickup.','Baby & Kids',23.00,1,'fa860a22-7319-4bbe-a47a-51022407c4d5.jpg','ACTIVE'),(100,16,'Manual Staple Gun','Demo listing (illustrative image). Good condition. Trigger works. Includes a partial box of compatible staples.','Tools & DIY',13.00,1,'086f83c9-468b-49b2-bbb3-1ad1fdafc70c.jpg','ACTIVE'),(101,16,'Micro Four Thirds Zoom Lens','Demo listing (illustrative image). Good condition. Zoom and focus rings move smoothly. Includes front and rear caps.','Photography',94.00,1,'3fb33b3a-5b27-4959-ba35-9b45e0665041.jpg','ACTIVE'),(102,16,'Padded Electric Guitar Bag','Demo listing (illustrative image). Good condition. Zippers and shoulder straps intact. Light rubbing at the base.','Music',22.00,1,'480cf414-12be-4f1f-af05-4f0bdbe8750d.jpg','ACTIVE'),(103,16,'Personal Finance Basics Book','Demo listing (illustrative image). Good condition. Lightly highlighted paperback. Complete index included.','Books',9.00,1,'b1d56b4c-aef6-4de0-94c2-dec7f31b108e.jpg','ACTIVE'),(104,16,'Six-Millimeter Yoga Mat','Demo listing (illustrative image). Good condition. Washed mat with a carry strap. Slight compression at one edge.','Sports',10.00,1,'c23e7177-b7f9-480f-82b9-0fe117936786.jpg','ACTIVE'),(105,16,'Tall Arc Floor Lamp','Demo listing (illustrative image). Good condition. Foot switch tested. A small scratch on the base.','Home & Living',47.00,1,'11f896cf-9672-4c1e-ae50-e6524f5223d4.jpg','ACTIVE'),(106,16,'Wireless Game Controller','Demo listing (illustrative image). Good condition. Both thumbsticks and triggers tested. Rear shell has light scratches. Cable included.','Gaming',23.00,1,'ab7bbdde-9f0e-4703-9467-e2018a627ebc.jpg','ACTIVE'),(107,16,'Wooden Dollhouse Furniture Set','Demo listing (illustrative image). Good condition. Includes a bed, table, chairs, and small cabinet. Minor finish wear.','Baby & Kids',15.00,1,'a1258a5c-4a69-408f-b5b0-b0ba5814bc81.jpg','ACTIVE'),(108,16,'Wooden Stacking Tower Game','Demo listing (illustrative image). Good condition. All blocks included. Light marks on several pieces.','Games',12.00,1,'415039a7-4674-4d95-bf88-23f58566c951.jpg','ACTIVE'),(109,19,'Adjustable Garden Hose Nozzle','Demo listing (illustrative image). Good condition. Six spray settings with a working lock lever.','Garden & Outdoor',10.00,1,'4d6d7c4f-43a9-4a88-b929-6d0e09d8575d.jpg','ACTIVE'),(110,19,'Bike Work Stand','Demo listing (illustrative image). Good condition. Clamp holds securely. Folds for storage and has light leg wear.','Bicycles',55.00,1,'3da03a71-8326-4c5e-92af-a2580d8645c2.jpg','ACTIVE'),(111,19,'Blackout Curtain Pair','Demo listing (illustrative image). Good condition. Two 140 by 220 cm panels. Eyelets are intact.','Home & Living',23.00,1,'8657457e-d331-4e4c-a7a5-22b2d30e30cd.jpg','ACTIVE'),(112,19,'Canvas Tote Bag','Demo listing (illustrative image). Good condition. Sturdy carry handles and inside pocket. Small ink mark near the base.','Fashion',9.00,1,'a829e2b2-dfba-4191-b900-d30e68f74a8c.jpg','ACTIVE'),(113,19,'Child-Size Craft Table','Demo listing (illustrative image). Fair condition. Stable legs and a washable top with marker traces. Local pickup.','Baby & Kids',28.00,1,'fb906409-9246-421e-a2e1-b8a2271dc83e.jpg','ACTIVE'),(114,19,'Compact Dehumidifier','Demo listing (illustrative image). Good condition. Runs quietly. Tank and float switch tested.','Appliances',32.00,1,'8038a536-5444-4042-ae7d-842d6b199a12.jpg','ACTIVE'),(115,19,'Family Trivia Game','Demo listing (illustrative image). Good condition. Question decks and score markers included. Rules booklet intact.','Games',14.00,1,'0d6b1491-b1bd-440d-a195-bd1809c1138d.jpg','ACTIVE'),(116,19,'Flight Simulator Joystick','Demo listing (illustrative image). Good condition. Stick, throttle, and trigger tested. USB-powered.','Gaming',31.00,1,'a1d0be67-83dc-4c94-b72d-e5518f5bcd6a.jpg','ACTIVE'),(117,19,'Folding Workbench','Demo listing (illustrative image). Fair condition. Hinges and clamping handles operate. Work surface shows drill marks. Local pickup.','Tools & DIY',36.00,1,'f8c3193c-5fcf-4300-8fe3-569c84320647.jpg','ACTIVE'),(118,19,'Full HD Webcam','Demo listing (illustrative image). Like new condition. 1080p USB camera with adjustable clip. Includes the privacy cover.','Electronics',19.00,1,'83d4c06c-2268-4e56-b374-9329fb4ca055.jpg','ACTIVE'),(119,19,'Guitar Capo and Slide Set','Demo listing (illustrative image). Good condition. Capo clamp holds firmly. Glass slide has smooth edges.','Music',10.00,1,'5e8e07e3-aab9-4662-af36-825cbbc3885a.jpg','ACTIVE'),(120,19,'Inline Skates','Demo listing (illustrative image). Good condition. EU size 42. Wheels roll smoothly and buckles fasten securely.','Sports',44.00,1,'b4409a65-6d37-4ad9-847c-6763b123bf56.jpg','ACTIVE'),(121,19,'Leather Messenger Bag','Demo listing (illustrative image). Well used. Brown leather with an adjustable shoulder strap and working buckles. Visible scuffs on the corners.','Fashion',36.00,1,'0e44fbcc-e853-4401-a0c3-5c2ffdecf8f8.jpg','ACTIVE'),(122,19,'Reflector Disc Set','Demo listing (illustrative image). Good condition. Five surfaces with a zip pouch. Silver side has slight creasing.','Photography',15.00,1,'b105d8c8-8afe-48bf-8ba9-1af8e11f6d1a.jpg','ACTIVE'),(123,19,'Tape Measure and Spirit Level','Demo listing (illustrative image). Good condition. Tape retracts cleanly and vial is readable.','Tools & DIY',14.00,1,'9c979fcb-a894-4ebd-914a-1bd725796bf8.jpg','ACTIVE'),(124,19,'Vintage Baking Cookbook','Demo listing (illustrative image). Fair condition. Softcover with a few recipe annotations and worn cover corners.','Books',9.00,1,'1d49c433-d57e-47e0-bbe3-434da0e7ff9d.jpg','ACTIVE'),(125,19,'Watercolor Technique Guide','Demo listing (illustrative image). Good condition. Step-by-step painting guide. Some notes beside the exercises.','Books',11.00,1,'e3656933-d4a3-4beb-a071-57d3691826cb.jpg','ACTIVE'),(126,19,'Wooden Train Track Set','Demo listing (illustrative image). Good condition. Includes curved and straight track pieces plus one train. A few pieces show paint wear.','Baby & Kids',20.00,1,'5c80a7a9-27e8-4283-9799-f96fe516bb77.jpg','ACTIVE'),(127,23,'1000-Piece Landscape Puzzle','Demo listing (illustrative image). Good condition. Completed once with all pieces present. Box corners show wear.','Games',10.00,1,'e84a05c1-7343-406f-a7e6-b2149543ca03.jpg','ACTIVE'),(128,23,'27-inch Display Monitor','Demo listing (illustrative image). Good condition. 1440p panel with HDMI and DisplayPort. Stand has a small scuff.','Electronics',119.00,1,'6c3fe40f-e640-4196-aa54-53057e3f72ec.jpg','ACTIVE'),(129,23,'Camera Tripod','Demo listing (illustrative image). Good condition. Foldable aluminum tripod with a quick-release plate. Light scratches on the legs.','Photography',32.00,1,'d38b99c6-639c-4c8e-b9b1-f36393f058c4.jpg','ACTIVE'),(130,23,'Carbon-Look Bottle Cage Pair','Demo listing (illustrative image). Like new condition. Two plastic cages. Four mounting bolts included.','Bicycles',10.00,1,'a431966a-fb5c-49b8-9abd-b4326bd09dd4.jpg','ACTIVE'),(131,23,'Classic Mystery Novel Bundle','Demo listing (illustrative image). Good condition. Four paperback mysteries with yellowing at the edges.','Books',15.00,1,'b0f5fda4-6ec8-4620-a1b7-f48223655a78.jpg','ACTIVE'),(132,23,'Compact Camping Lantern','Demo listing (illustrative image). Good condition. Battery contacts clean. Two light settings tested.','Garden & Outdoor',13.00,1,'bc912a76-9189-4c55-8107-406e8a85c944.jpg','ACTIVE'),(133,23,'Cordless Drill Kit','Demo listing (illustrative image). Good condition. Chuck, reverse, and speed trigger tested. Includes one battery and charger.','Tools & DIY',39.00,1,'9ab49431-0276-4e7f-9395-281036d6da8a.jpg','ACTIVE'),(134,23,'Intro to Java Programming','Demo listing (illustrative image). Good condition. Paperback with a few highlighted pages in the opening chapters. Binding is tight.','Books',14.00,1,'3ecb0522-f868-4fe6-b4d1-aa17bf206f67.jpg','ACTIVE'),(135,23,'Kids\' Balance Bike','Demo listing (illustrative image). Good condition. Seat height adjusts and wheels spin freely. Local pickup.','Baby & Kids',29.00,1,'4822fd46-aa50-452f-91f5-922d09890b3b.jpg','ACTIVE'),(136,23,'Linen Trousers','Demo listing (illustrative image). Good condition. Size M with a 76 cm waist. No visible tears.','Fashion',19.00,1,'4af8d0c0-44a8-4838-adde-c67cbaf3586e.jpg','ACTIVE'),(137,23,'Manual Flash Unit','Demo listing (illustrative image). Good condition. Fires reliably in manual mode. Battery door has light wear.','Photography',24.00,1,'de5e333a-e806-4063-a753-20358304cf6f.jpg','ACTIVE'),(138,23,'Padded Camera Sling','Demo listing (illustrative image). Good condition. Zip and strap work. Includes two adjustable padded dividers. Outer pocket has a scuff.','Photography',18.00,1,'5ce7b379-58e3-4749-b413-d1ba857ff34b.jpg','ACTIVE'),(139,23,'Personal Smoothie Blender','Demo listing (illustrative image). Good condition. Motor and lid tested. Includes one reusable cup.','Appliances',25.00,1,'67b5f4c7-d47b-4730-8f4c-5103340cb74f.jpg','ACTIVE'),(140,23,'Rear Bicycle Pannier','Demo listing (illustrative image). Good condition. Single 17 L bag. Mounting clips and buckle work. Includes rain cover.','Bicycles',18.00,1,'06d95e2a-7820-48dc-ba8b-a8206d6fa8f8.jpg','ACTIVE'),(141,23,'Resistance Band Set','Demo listing (illustrative image). Like new condition. Five resistance levels with handles and a drawstring bag.','Sports',11.00,1,'e851039b-c239-4527-8e38-f8ecaf4444f9.jpg','ACTIVE'),(142,23,'RGB Gaming Keyboard','Demo listing (illustrative image). Good condition. Full-size keyboard with tested lighting and keys. Light shine on common keys.','Gaming',39.00,1,'74da0a83-24b0-4d2f-816a-e99e1e51880d.jpg','ACTIVE'),(143,23,'Small Bench Vise','Demo listing (illustrative image). Good condition. Jaw and swivel base operate smoothly. Mounting bolts included.','Tools & DIY',32.00,1,'38aae8f6-acad-4e56-be87-e3c5a4f339f0.jpg','ACTIVE'),(144,23,'Soprano Ukulele','Demo listing (illustrative image). Good condition. Four strings fitted. Lightweight gig bag included.','Music',29.00,1,'d20c47cf-1271-45bd-81f8-eea258afbfdd.jpg','ACTIVE'),(145,23,'Woven Laundry Basket','Demo listing (illustrative image). Good condition. Lid and handles intact. A few loose fibers near the rim.','Home & Living',14.00,1,'869e5dc6-5093-44d8-b9fd-41e4e23d9eb0.jpg','ACTIVE'),(146,26,'Adjustable Dumbbell Pair','Demo listing (illustrative image). Good condition. Two handles, four collars, and 12 kg of plates. Light surface wear. Local pickup.','Sports',38.00,1,'1a3d4dc0-8c6d-4fcb-bdf8-819a5de53e1a.jpg','ACTIVE'),(147,26,'Camera Cleaning Kit','Demo listing (illustrative image). Like new condition. Includes blower, brush, and unused lens tissues.','Photography',8.00,1,'b69cbe6a-920c-4172-bd96-7a9b5c650c76.jpg','ACTIVE'),(148,26,'Chain Cleaning Tool','Demo listing (illustrative image). Good condition. Brushes and housing intact. Rinsed after use.','Bicycles',8.00,1,'74522c0f-5139-4d4d-b692-9c515360ac8b.jpg','ACTIVE'),(149,26,'Climbing Chalk Bag','Demo listing (illustrative image). Good condition. Drawcord closes fully. Waist strap included.','Sports',10.00,1,'8540a093-5918-4190-8b75-e11cc53fc8e4.jpg','ACTIVE'),(150,26,'Compact Guitar Delay Pedal','Demo listing (illustrative image). Good condition. Bypass and time controls tested. Power supply sold separately.','Music',33.00,1,'edf5c152-8bc2-4395-a8ed-686090f8dc57.jpg','ACTIVE'),(151,26,'Cordless Hand Vacuum','Demo listing (illustrative image). Good condition. Charges and runs. Includes a crevice nozzle.','Appliances',28.00,1,'b09b1c8a-8131-4763-96f2-5f27b9863276.jpg','ACTIVE'),(152,26,'Floating Wall Shelf Set','Demo listing (illustrative image). Good condition. Three lightweight shelves with brackets. Bring suitable wall anchors.','Home & Living',18.00,1,'0310d8d2-f218-4feb-bc58-0b015a7002ac.jpg','ACTIVE'),(153,26,'Foam Building Block Bundle','Demo listing (illustrative image). Good condition. Thirty soft pieces with a mesh storage bag.','Baby & Kids',17.00,1,'f64b8c74-82bf-4844-b7ad-a894f8a63d22.jpg','ACTIVE'),(154,26,'Folding Camp Table','Demo listing (illustrative image). Good condition. Leg locks work. Aluminum top has a small dent along one edge.','Garden & Outdoor',30.00,1,'2585eb74-150c-4d35-9c62-de04e9ddcdbc.jpg','ACTIVE'),(155,26,'Full-Size Acoustic Guitar','Demo listing (illustrative image). Good condition. Steel-string guitar with a soft bag. Minor finish scuff. Recently fitted with strings.','Music',72.00,1,'548d1d24-2282-489d-87e5-67babf6518bd.jpg','ACTIVE'),(156,26,'Game Cartridge Storage Case','Demo listing (illustrative image). Like new condition. Holds 24 cartridges. Case closes securely.','Gaming',9.00,1,'d7fa3a4d-94de-4cf9-bcc5-ef2708312c2f.jpg','ACTIVE'),(157,26,'Handheld Game Console','Demo listing (illustrative image). Good condition. Display, buttons, and cartridge slot tested. Charger included.','Gaming',58.00,1,'23ab3e43-5225-4678-88e6-194da294dc56.jpg','ACTIVE'),(158,26,'Padded Play Mat','Demo listing (illustrative image). Good condition. Foldable 120 × 90 cm mat. Light creasing on one panel.','Baby & Kids',14.00,1,'97f4ea0e-07b4-468f-8a5e-32aadc1eda53.jpg','ACTIVE'),(159,26,'Silk Neck Scarf','Demo listing (illustrative image). Like new condition. Square patterned scarf with intact rolled edges.','Fashion',14.00,1,'d9099027-c5f2-4fd9-904c-7996d0d6d43c.jpg','ACTIVE'),(160,26,'Tabletop Dice Set','Demo listing (illustrative image). Like new condition. Seven polyhedral dice in a small case.','Games',9.00,1,'351aaa43-5a3e-408f-8fb7-9a390bcd1af1.jpg','ACTIVE'),(161,26,'USB Desktop Microphone','Demo listing (illustrative image). Good condition. Mute button and level control work. Stand included.','Electronics',26.00,1,'a2d4acb8-e289-4cd0-96d8-9a5232e0efad.jpg','ACTIVE'),(162,26,'USB-C Monitor','Demo listing (illustrative image). Good condition. 24-inch 1080p display with HDMI and USB-C inputs. Stand and power adapter included.','Electronics',85.00,1,'059319e1-94fe-49af-9866-290b004541e2.jpg','ACTIVE'),(163,26,'Vegetarian Weeknight Cookbook','Demo listing (illustrative image). Good condition. Paperback with a few bookmarked recipes. No torn pages.','Books',12.00,1,'9b30f50a-65af-4482-8f2f-369c4977993f.jpg','ACTIVE'),(164,26,'Woodworking Chisel Set','Demo listing (illustrative image). Fair condition. Four chisels with serviceable handles. Edges need sharpening.','Tools & DIY',21.00,1,'fc2ddff9-e354-4df8-aa9e-460d2015aa1b.jpg','ACTIVE'),(165,27,'Adjustable Kettlebell','Demo listing (illustrative image). Good condition. Weight selector locks properly. Handle has light surface marks.','Sports',35.00,1,'100bc716-a9dd-48d2-8a13-36677451bd41.jpg','ACTIVE'),(166,27,'Bike Handlebar Phone Mount','Demo listing (illustrative image). Good condition. Clamp and retention bands work. Minor scratches on the bracket.','Bicycles',10.00,1,'cb37dd09-033b-40c1-8289-a00e20f02860.jpg','ACTIVE'),(167,27,'City Commuter Bicycle','Demo listing (illustrative image). Fair condition. Medium frame with six speeds. Gears shift. Front brake rubs slightly and needs adjustment. Local pickup.','Bicycles',110.00,1,'ad23ea0b-61a3-4af6-8f50-cb3b9ad1cc93.jpg','ACTIVE'),(168,27,'Cooperative Adventure Board Game','Demo listing (illustrative image). Good condition. Cards, tokens, and rules counted. Lid has minor shelf wear.','Games',24.00,1,'d25951fa-1b09-4fa0-b0ea-d8019eb716aa.jpg','ACTIVE'),(169,27,'Corduroy Overshirt','Demo listing (illustrative image). Good condition. Size M with working buttons. Slight fading at the elbows.','Fashion',20.00,1,'bd17ba18-96c0-455e-827c-3a691f89211b.jpg','ACTIVE'),(170,27,'Digital Metronome','Demo listing (illustrative image). Good condition. Tempo, volume, and tap function tested.','Music',12.00,1,'099ae71e-5c5d-444b-b6c1-34def3666920.jpg','ACTIVE'),(171,27,'Digital Multimeter','Demo listing (illustrative image). Good condition. Display and DC voltage range tested. Probe pair included.','Tools & DIY',17.00,1,'9fc88828-4e2e-4b55-9625-163de8d16d81.jpg','ACTIVE'),(172,27,'Drip Coffee Maker','Demo listing (illustrative image). Good condition. Brewing tested. Glass carafe has an intact handle.','Appliances',22.00,1,'7500058c-8c2a-466e-a471-d32daab7056b.jpg','ACTIVE'),(173,27,'Entry-Level DSLR Camera','Demo listing (illustrative image). Good condition. Includes a kit zoom, battery, and charger. Lens cap included.','Photography',145.00,1,'7db3f484-1f58-407b-95ba-00025b7d4904.jpg','ACTIVE'),(174,27,'Fight Stick Controller','Demo listing (illustrative image). Fair condition. Eight-button arcade stick with a scuffed top panel. Buttons tested.','Gaming',54.00,1,'f20af874-bd47-4102-a552-ca0ac1b6fb92.jpg','ACTIVE'),(175,27,'Folding Camping Chair','Demo listing (illustrative image). Good condition. Frame locks correctly. Carry sack included.','Garden & Outdoor',20.00,1,'3763fb49-ed9e-4d80-8dc5-2db7c78a0e9f.jpg','ACTIVE'),(176,27,'Mechanical Keyboard','Demo listing (illustrative image). Good condition. Compact wired keyboard with tactile switches. All keys work, with light shine on the spacebar.','Electronics',49.90,1,'94846373-6f57-4ba0-be74-2b353f8ed12c.jpg','ACTIVE'),(177,27,'Mirrorless Camera Body','Demo listing (illustrative image). Good condition. Shutter and display tested. Includes body cap, one battery, and charger. Lens sold separately.','Photography',210.00,1,'9cc25878-0675-4e3e-a244-bf3f067f1e01.jpg','ACTIVE'),(178,27,'Oscillating Desk Fan','Demo listing (illustrative image). Good condition. Three speeds and oscillation tested. Visible scratches on the base.','Appliances',17.00,1,'c347f6ae-29b7-4e0f-ab70-7e87de7b0794.jpg','ACTIVE'),(179,27,'Practical SQL Workbook','Demo listing (illustrative image). Good condition. Paperback with a few pencil notes. Answer section intact.','Books',16.00,1,'74bbba1a-4f83-45b2-84f3-5eccc8c6dd7c.jpg','ACTIVE'),(180,27,'Small Carry-On Suitcase','Demo listing (illustrative image). Fair condition. Wheels and handle work. Outer shell has travel scuffs. Measures 52 × 35 × 22 cm.','Fashion',32.00,1,'5812c8f3-fe27-4c20-88f3-4859df748742.jpg','ACTIVE'),(181,27,'Stackable Dining Chair Pair','Demo listing (illustrative image). Good condition. Two wooden chairs with stable frames. One seat has a superficial scratch.','Home & Living',49.00,1,'fac72b5d-c70e-402c-9e8d-091e3c130378.jpg','ACTIVE'),(182,27,'Strategy Board Game','Demo listing (illustrative image). Good condition. All pieces and rules are included. The box has a small dent on one corner.','Games',19.00,1,'490a3814-1e67-4fc0-be1b-b3cf19117c5b.jpg','ACTIVE'),(183,27,'USB-C Docking Station','Demo listing (illustrative image). Good condition. Dual HDMI outputs and Ethernet tested. Includes the original power adapter.','Electronics',34.00,1,'087fe06e-a0e5-43a3-bf56-f7f01eec8a68.jpg','ACTIVE'),(184,27,'Wooden Shape Sorter','Demo listing (illustrative image). Good condition. Six shapes included. Paint worn lightly at the corners.','Baby & Kids',12.00,1,'63418c56-adbd-423a-96ef-89f0ff89c797.jpg','ACTIVE'),(185,28,'Children\'s Picture Book Bundle','Demo listing (illustrative image). Good condition. Six illustrated books. Light shelf wear. Pages are complete.','Books',13.00,1,'ca3b0b7a-56a2-421b-9bef-bbbf8b45c586.jpg','ACTIVE'),(186,28,'Children\'s Raincoat','Demo listing (illustrative image). Good condition. Size 110 cm. Front snaps work. Small mark near the hem.','Baby & Kids',11.00,1,'7d6376ac-6752-4654-9a5a-90d91f5eb308.jpg','ACTIVE'),(187,28,'Cycling Multi-Tool','Demo listing (illustrative image). Good condition. Hex keys and screwdriver tips in a folding body.','Bicycles',11.00,1,'c7351e45-458f-4e90-9add-46c58ed29627.jpg','ACTIVE'),(188,28,'Desktop Air Purifier','Demo listing (illustrative image). Fair condition. Fan speeds work. Replacement filter recommended.','Appliances',30.00,1,'9f66a1ac-5a4e-45c0-af4d-cc2e8defaed3.jpg','ACTIVE'),(189,28,'E-ink E-reader','Demo listing (illustrative image). Good condition. Six-inch display, front light, and page controls work. Charging cable included.','Electronics',55.00,1,'329ba9bd-0db4-4713-bcb6-0a036b3308a3.jpg','ACTIVE'),(190,28,'Garden Hand Tool Trio','Demo listing (illustrative image). Good condition. Trowel, fork, and cultivator. Light surface marks.','Garden & Outdoor',12.00,1,'4f65e00e-0a64-4502-ac01-16ebc5d478ea.jpg','ACTIVE'),(191,28,'Hardcover Book Set','Demo listing (illustrative image). Good condition. Three hardcover novels with clean pages and light wear on the covers.','Books',18.00,1,'19dc99e4-3dd0-4ec7-aebb-0a9a324a2549.jpg','ACTIVE'),(192,28,'Lightweight Rain Jacket','Demo listing (illustrative image). Good condition. Size M. Zipper and hood drawcord work.','Fashion',29.00,1,'e6e7aa0b-b2d2-44ed-bc96-7f10f151fb8b.jpg','ACTIVE'),(193,28,'Modern Poetry Anthology','Demo listing (illustrative image). Like new condition. Clean pages and a tight binding.','Books',10.00,1,'0f8ecda2-535a-403d-8577-b7c9888c93e7.jpg','ACTIVE'),(194,28,'Pattern-Building Tile Game','Demo listing (illustrative image). Good condition. Tile set complete. Includes the original drawstring bag.','Games',20.00,1,'c6c0eb4b-dceb-458f-a48c-50e2d64ffaf5.jpg','ACTIVE'),(195,28,'Picture Matching Card Game','Demo listing (illustrative image). Good condition. Complete card set with instructions. Box has soft corners.','Baby & Kids',8.00,1,'4f478823-f528-41cb-ab01-12776d3ccd7c.jpg','ACTIVE'),(196,28,'Portable Arcade Game System','Demo listing (illustrative image). Fair condition. Screen and controls work. Faint cosmetic scratches on the case.','Gaming',46.00,1,'de7d188a-0e6e-4b87-a938-38a34c931e1d.jpg','ACTIVE'),(197,28,'Precision Screwdriver Kit','Demo listing (illustrative image). Like new condition. Bit assortment checked. Includes case and magnetic bit holder.','Tools & DIY',11.00,1,'c5adad55-698d-451a-9af0-6b11febbb0aa.jpg','ACTIVE'),(198,28,'Rechargeable Work Light','Demo listing (illustrative image). Good condition. Two brightness settings tested. Charging cable included.','Tools & DIY',19.00,1,'d95cf139-98aa-4b78-8160-e0a4f9c447bd.jpg','ACTIVE'),(199,28,'Table Tennis Paddle Pair','Demo listing (illustrative image). Good condition. Two paddles with a zip pouch. Rubber edges show minor wear.','Sports',16.00,1,'35ce0662-3463-4b8e-9253-f9af133b4fa9.jpg','ACTIVE'),(200,28,'Telescopic Phone Selfie Stick','Demo listing (illustrative image). Good condition. Adjustable phone clamp and working twist locks.','Photography',9.00,1,'c46897b4-f52d-44c5-8e24-6543a59fa9ff.jpg','ACTIVE'),(201,28,'Two-Channel Audio Interface','Demo listing (illustrative image). Good condition. Both inputs and headphone output tested. USB cable included.','Music',52.00,1,'4f90db6a-8e4c-4822-842f-8f70f0478c70.jpg','ACTIVE'),(202,28,'Upholstered Storage Bench','Demo listing (illustrative image). Good condition. Lift-up lid works and inner compartment is clean. Local pickup.','Home & Living',58.00,1,'e3056ca7-3ff9-40e5-8e34-846e9cbb7be5.jpg','ACTIVE'),(203,29,'50mm Prime Lens','Demo listing (illustrative image). Good condition. Autofocus works. Front element looks clean. Both caps included. Confirm the mount before buying.','Photography',72.00,1,'3c40c7bd-3e5d-45f1-904f-8c5888bd3b90.jpg','ACTIVE'),(204,29,'Alphabet Puzzle Board','Demo listing (illustrative image). Good condition. All letters present. A few lift knobs show wear.','Baby & Kids',8.00,1,'d7156333-01ed-4b11-9a02-781e9ebaea32.jpg','ACTIVE'),(205,29,'Classic Wooden Chess Set','Demo listing (illustrative image). Good condition. All 32 pieces included. Board folds for storage.','Games',19.00,1,'0206dc00-d88e-4e16-89c2-bafad41eb62d.jpg','ACTIVE'),(206,29,'Clip-On Guitar Tuner','Demo listing (illustrative image). Like new. LCD display and clip were tested. A working battery is included.','Music',9.00,1,'05db87cc-db6f-4398-9373-7182bed7d604.jpg','ACTIVE'),(207,29,'Clip-On Instrument Microphone','Demo listing (illustrative image). Good condition. Clip grips securely. Cable and connector inspected.','Music',25.00,1,'e3ce8d6a-8d94-4183-a3f0-7cd4a0890915.jpg','ACTIVE'),(208,29,'Compact Action Camera','Demo listing (illustrative image). Good condition. Records 1080p video. Includes a clip mount and USB cable.','Photography',42.00,1,'4a1ae4f5-f5cd-4fb9-829b-67e4506c250c.jpg','ACTIVE'),(209,29,'Console Carry Case','Demo listing (illustrative image). Good condition. Padded pouch with intact zips and a separate compartment for cables.','Gaming',12.00,1,'8f963684-dff3-44d7-8113-c55109f73252.jpg','ACTIVE'),(210,29,'Electric Kettle','Demo listing (illustrative image). Good condition. Automatic shutoff tested. Interior descaled.','Appliances',14.00,1,'de590730-49d0-494e-9b5e-43ec73fc51b9.jpg','ACTIVE'),(211,29,'Foam Roller and Massage Ball','Demo listing (illustrative image). Good condition. Firm roller and textured ball. Both cleaned after use.','Sports',12.00,1,'27f6ce6d-71d7-4f4c-ba53-8da244fbe523.jpg','ACTIVE'),(212,29,'Folding Bicycle','Demo listing (illustrative image). Good condition. 20-inch wheels. Frame folds and locks correctly. Small scuffs near the hinge. Local pickup.','Bicycles',140.00,1,'e307af7f-7787-4434-9d5e-451ab21d6a1d.jpg','ACTIVE'),(213,29,'Gaming Mouse','Demo listing (illustrative image). Like new. Wired mouse with adjustable sensitivity. Buttons and scroll wheel were tested.','Gaming',24.50,1,'2ca51220-da2c-4d70-a3b7-90c04c485686.jpg','ACTIVE'),(214,29,'Hand Saw and Miter Box','Demo listing (illustrative image). Good condition. Fine-tooth blade and reusable miter box. Light surface wear.','Tools & DIY',13.00,1,'71d005e8-8fff-4af3-ad70-6348305636a7.jpg','ACTIVE'),(215,29,'Handheld Garment Steamer','Demo listing (illustrative image). Like new condition. Heats and steams normally. Includes a fabric brush and measuring cup.','Appliances',20.00,1,'e0d9d412-010d-400a-b9fb-47c2513b4d87.jpg','ACTIVE'),(216,29,'Illustrated World Atlas','Demo listing (illustrative image). Good condition. Hardcover maps with minor spine wear. Suitable for general reference.','Books',13.00,1,'636a0199-6a71-44c6-9f89-3be8bad1ee15.jpg','ACTIVE'),(217,29,'Leather Ankle Boots','Demo listing (illustrative image). Good condition. EU size 39. Soles are sound and toes lightly scuffed.','Fashion',34.00,1,'1ba51a60-07c8-4b73-8480-578cc58e90dc.jpg','ACTIVE'),(218,29,'Portable 1 TB SSD','Demo listing (illustrative image). Good condition. USB-C external drive tested for file transfer. Short cable included.','Electronics',49.00,1,'b4e719ee-f6ed-436f-b9a5-452645d67fd2.jpg','ACTIVE'),(219,29,'Rear LED Bike Light','Demo listing (illustrative image). Good condition. All brightness modes tested. USB charging cable included.','Bicycles',9.00,1,'1b05714e-954f-4075-8f58-1898d8622f86.jpg','ACTIVE'),(220,29,'Three-Drawer Dresser','Demo listing (illustrative image). Fair condition. Drawers open smoothly. Some chipped finish along the base. Local pickup.','Home & Living',85.00,1,'11413515-10bd-4cb7-9671-723b775284b2.jpg','ACTIVE'),(221,29,'Two-Person Dome Tent','Demo listing (illustrative image). Good condition. Includes rain fly, poles, and stakes. Seams show typical wear.','Garden & Outdoor',42.00,1,'bea74dc9-776a-4c66-a502-623fa4d56f4c.jpg','ACTIVE'),(222,29,'Water-Resistant Daypack','Demo listing (illustrative image). Good condition. 18 L capacity with a padded laptop sleeve. Zips work. Faint mark on the front pocket.','Fashion',17.00,1,'160d53ac-3224-4a2d-9db3-c9b8d4bd7f25.jpg','ACTIVE'),(223,30,'Basketball Size 7','Demo listing (illustrative image). Good condition. Pebbled surface has light wear. Holds air after inflation.','Sports',15.00,1,'3571f3fc-4a5b-4a96-97e9-37560a8bc3ed.jpg','ACTIVE'),(224,30,'Beginner Japanese Textbook Set','Demo listing (illustrative image). Good condition. Textbook and workbook included. Some exercises have pencil notes.','Books',24.00,1,'8242d07b-154b-4342-94c5-a2272cc04143.jpg','ACTIVE'),(225,30,'Bicycle Saddle Bag','Demo listing (illustrative image). Good condition. Compact zipped pouch with intact under-seat straps.','Bicycles',12.00,1,'61ee51da-70ed-477c-9342-bdc59ac3af64.jpg','ACTIVE'),(226,30,'Camera Remote Shutter','Demo listing (illustrative image). Like new condition. Wired shutter release with two-stage button. Check the camera connector before buying.','Photography',10.00,1,'bcc5ac41-50e7-4743-a46b-c42de598dacd.jpg','ACTIVE'),(227,30,'Claw Hammer and Nail Puller Set','Demo listing (illustrative image). Good condition. Handles are secure. Heads show light marks from use.','Tools & DIY',12.00,1,'31e3a161-8309-4801-86a2-d25438e5ca90.jpg','ACTIVE'),(228,30,'Controller Charging Dock','Demo listing (illustrative image). Good condition. Dual charging bays work. USB power cable included.','Gaming',16.00,1,'0cc38e9a-7b63-4f8e-ab71-48f3e928c710.jpg','ACTIVE'),(229,30,'Cotton Area Rug','Demo listing (illustrative image). Good condition. Measures 120 by 170 cm. Washed, with mild fading at one end.','Home & Living',29.00,1,'db9fcbb6-87f0-4856-91ef-0d120a786bfe.jpg','ACTIVE'),(230,30,'Countertop Waffle Maker','Demo listing (illustrative image). Good condition. Both plates heat evenly. Light cosmetic wear on lid.','Appliances',18.00,1,'e55f1041-508f-417e-a69d-1ec6a197e00a.jpg','ACTIVE'),(231,30,'Floor Bicycle Pump','Demo listing (illustrative image). Good condition. Fits Presta and Schrader valves. Gauge responds during inflation.','Bicycles',12.00,1,'39fe9a75-7027-4ce7-9801-28e159d034d6.jpg','ACTIVE'),(232,30,'Insulated Picnic Cooler','Demo listing (illustrative image). Good condition. 18 L case with intact lid seal and carry handle.','Garden & Outdoor',23.00,1,'5501c70e-c326-4f0c-8c17-4ec44380770e.jpg','ACTIVE'),(233,30,'Keyboard Sustain Pedal','Demo listing (illustrative image). Good condition. Spring returns properly. Polarity switch tested.','Music',15.00,1,'4325dae8-c570-4992-9085-a1c176c5f4f3.jpg','ACTIVE'),(234,30,'LED Video Light Panel','Demo listing (illustrative image). Like new condition. Brightness and color temperature controls tested. Power adapter included.','Photography',25.00,1,'ed3fe784-cf81-4b60-8f59-840911e45943.jpg','ACTIVE'),(235,30,'Merino Knit Sweater','Demo listing (illustrative image). Good condition. Size L with light pilling on the cuffs.','Fashion',28.00,1,'1cc8cd53-ab7d-48cf-86d1-8a5a464b806d.jpg','ACTIVE'),(236,30,'Socket Wrench Set','Demo listing (illustrative image). Good condition. Metric sockets from 8 to 19 mm with ratchet. Carry case has a broken latch.','Tools & DIY',19.00,1,'18ca3643-c436-4a2a-b6c7-8521a5dbfe75.jpg','ACTIVE'),(237,30,'Stacking Cup Set','Demo listing (illustrative image). Like new condition. Eight cups nest and stack. All pieces included.','Baby & Kids',7.00,1,'caa2ce0b-f4c1-4f7d-be44-52bd1de9e350.jpg','ACTIVE'),(238,30,'Travel Backgammon Set','Demo listing (illustrative image). Good condition. All counters, dice, and cups included in a zip case.','Games',13.00,1,'73f96a39-879e-4a49-99f8-0c1ed07c7aa8.jpg','ACTIVE'),(239,30,'Travel Phrasebook Collection','Demo listing (illustrative image). Good condition. Three pocket-size phrasebooks in readable condition.','Books',12.00,1,'b8e21eac-a708-4379-acb1-0eac0e5ec4d4.jpg','ACTIVE'),(240,30,'Vintage Table Lamp','Demo listing (illustrative image). Good condition. Olive-green lamp with a working switch. Small marks on the base. Bulb included.','Home & Living',42.00,1,'d9fcab79-b923-45b0-906c-07241d2f90e6.jpg','ACTIVE'),(241,30,'Wi-Fi 6 Router','Demo listing (illustrative image). Good condition. Factory reset and tested. Includes its power adapter.','Electronics',44.00,1,'0177ee97-5776-4301-9f58-64ae7a8a042c.jpg','ACTIVE');
/*!40000 ALTER TABLE `product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `review`
--

DROP TABLE IF EXISTS `review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `review` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `reviewer_id` bigint NOT NULL,
  `reviewee_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `rating` int NOT NULL,
  `comment` varchar(2000) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_review_order_reviewer` (`order_id`,`reviewer_id`),
  KEY `idx_review_reviewer_id` (`reviewer_id`),
  KEY `idx_review_reviewee_id` (`reviewee_id`),
  KEY `idx_review_product_id` (`product_id`),
  KEY `idx_review_rating` (`rating`),
  KEY `idx_review_created_at` (`created_at`),
  CONSTRAINT `chk_review_order_id` CHECK ((`order_id` > 0)),
  CONSTRAINT `chk_review_participants` CHECK ((`reviewer_id` <> `reviewee_id`)),
  CONSTRAINT `chk_review_product_id` CHECK ((`product_id` > 0)),
  CONSTRAINT `chk_review_rating` CHECK ((`rating` between 1 and 5)),
  CONSTRAINT `chk_review_reviewee_id` CHECK ((`reviewee_id` > 0)),
  CONSTRAINT `chk_review_reviewer_id` CHECK ((`reviewer_id` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `review`
--

LOCK TABLES `review` WRITE;
/*!40000 ALTER TABLE `review` DISABLE KEYS */;
INSERT INTO `review` VALUES (2,2,4,5,47,5,'Good product quality and satisfactory delivery experience.','2026-12-10 10:47:54','2026-12-10 11:49:22');
/*!40000 ALTER TABLE `review` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `trades`
--

DROP TABLE IF EXISTS `trades`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `trades` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `requester_id` bigint NOT NULL,
  `recipient_id` bigint NOT NULL,
  `offered_product_id` bigint NOT NULL,
  `requested_product_id` bigint NOT NULL,
  `message` varchar(500) DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'PENDING',
  `requester_confirmed` tinyint(1) NOT NULL DEFAULT '0',
  `recipient_confirmed` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `active_product_low` bigint GENERATED ALWAYS AS ((case when (`status` in (_utf8mb4'PENDING',_utf8mb4'ACCEPTED')) then least(`offered_product_id`,`requested_product_id`) else NULL end)) STORED,
  `active_product_high` bigint GENERATED ALWAYS AS ((case when (`status` in (_utf8mb4'PENDING',_utf8mb4'ACCEPTED')) then greatest(`offered_product_id`,`requested_product_id`) else NULL end)) STORED,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_trades_active_pair` (`active_product_low`,`active_product_high`),
  KEY `idx_trades_requester_id` (`requester_id`),
  KEY `idx_trades_recipient_id` (`recipient_id`),
  KEY `idx_trades_offered_product` (`offered_product_id`),
  KEY `idx_trades_requested_product` (`requested_product_id`),
  KEY `idx_trades_status` (`status`),
  CONSTRAINT `chk_trades_completion` CHECK ((((`status` = _utf8mb4'COMPLETED') and (`requester_confirmed` = 1) and (`recipient_confirmed` = 1)) or ((`status` = _utf8mb4'ACCEPTED') and ((`requester_confirmed` <> 1) or (`recipient_confirmed` <> 1))) or ((`status` in (_utf8mb4'PENDING',_utf8mb4'REJECTED',_utf8mb4'CANCELLED')) and (`requester_confirmed` = 0) and (`recipient_confirmed` = 0)))),
  CONSTRAINT `chk_trades_participants` CHECK ((`requester_id` <> `recipient_id`)),
  CONSTRAINT `chk_trades_products` CHECK ((`offered_product_id` <> `requested_product_id`)),
  CONSTRAINT `chk_trades_recipient_confirmed` CHECK ((`recipient_confirmed` in (0,1))),
  CONSTRAINT `chk_trades_requester_confirmed` CHECK ((`requester_confirmed` in (0,1))),
  CONSTRAINT `chk_trades_status` CHECK ((`status` in (_utf8mb4'PENDING',_utf8mb4'ACCEPTED',_utf8mb4'REJECTED',_utf8mb4'CANCELLED',_utf8mb4'COMPLETED')))
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `trades`
--

LOCK TABLES `trades` WRITE;
/*!40000 ALTER TABLE `trades` DISABLE KEYS */;
INSERT INTO `trades` (`id`, `requester_id`, `recipient_id`, `offered_product_id`, `requested_product_id`, `message`, `status`, `requester_confirmed`, `recipient_confirmed`, `created_at`, `updated_at`) VALUES (1,5,6,49,50,'Hello, would you like to exchange these products?','COMPLETED',1,1,'2026-12-10 08:55:07','2026-12-10 08:56:07'),(2,5,6,49,50,'Hello, would you like to exchange these products?','REJECTED',0,0,'2026-12-10 08:56:24','2026-12-10 08:56:25'),(3,5,6,49,50,'Hello, would you like to exchange these products?','CANCELLED',0,0,'2026-12-10 08:56:35','2026-12-10 08:56:35'),(4,5,6,49,50,'Hello, would you like to exchange these products?','CANCELLED',0,0,'2026-12-10 08:59:35','2026-12-10 08:59:52'),(7,5,6,2,50,NULL,'COMPLETED',1,1,'2026-12-10 09:38:39','2026-12-10 09:39:14'),(8,6,5,13,49,NULL,'REJECTED',0,0,'2026-12-10 09:41:47','2026-12-10 09:42:13'),(9,6,5,48,47,'I want the guiter, if you want to trade.','CANCELLED',0,0,'2026-12-10 09:43:05','2026-12-10 09:43:40'),(10,6,5,34,21,NULL,'ACCEPTED',1,0,'2026-12-12 16:57:39','2026-12-12 16:58:43'),(11,6,5,34,38,NULL,'ACCEPTED',0,0,'2026-12-15 17:50:09','2026-12-15 17:50:49');
/*!40000 ALTER TABLE `trades` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` int NOT NULL AUTO_INCREMENT,
  `identity_id` int NOT NULL,
  `username` varchar(50) NOT NULL,
  `first_name` varchar(50) NOT NULL,
  `last_name` varchar(50) NOT NULL,
  `email` varchar(254) NOT NULL,
  `phone_number` varchar(20) DEFAULT NULL,
  `bio` varchar(500) DEFAULT NULL,
  `avatar_url` varchar(2048) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `identity_id` (`identity_id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=39 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,1,'test_buyer','Updated','Buyer','buyer@example.com','+8801700000002','Cross-account security test.','https://example.com/avatar.png'),(2,3,'test_seller','Test','Seller','seller@example.com','+8801700000003','TetraXchange seller test account.',NULL),(4,6,'sabbir','Md Mahamudul Hasan','Sabbir','sabbir@example.com','+88001608284740','Technology enthusiast and sustainable marketplace explorer.','/api/media/793c506c-e72b-493e-b6a4-1e49754d739b.jpg'),(5,7,'shaon','Shaon','Debnath','shaon@example.com',NULL,'Passionate about giving pre-owned products a second life.','/api/media/da127440-8f3e-431e-8a72-d54123325c51.jpg'),(6,8,'sahedul','Islam','Sahedul','sahedul@example.com','01608465474','Interested in electronics, gadgets and sustainable trading.','/api/media/e0e581c9-5542-4308-826d-2d498e77db69.png'),(7,9,'foysal','Ahamed','Foysal','foysal@example.com',NULL,'Exploring great deals and meaningful product exchanges.',NULL),(8,12,'babuvaiya','Baburao Ganpathrao','Aaapthe','babuvaiya@stargarage.com','18644665775','Dariya dil insan hai! Batli pee ta hai.',NULL),(9,15,'admin','System','Administrator','admin@tetraxchange.local',NULL,NULL,NULL),(10,16,'auction_test01','Auction','Tester01','auction01@example.com',NULL,'Dedicated auction testing account',NULL),(11,17,'auction_test02','Auction','Tester02','auction02@example.com',NULL,'Dedicated auction testing account',NULL),(12,18,'auction_test03','Auction','Tester03','auction03@example.com',NULL,'Dedicated auction testing account',NULL),(13,19,'amina_okafor','Amina','Okafor','amina_okafor@example.com',NULL,NULL,NULL),(14,20,'arjun_patel','Arjun','Patel','arjun_patel@example.com',NULL,NULL,NULL),(15,21,'daniel_kim','Daniel','Kim','daniel_kim@example.com',NULL,NULL,NULL),(16,22,'diego_garcia','Diego','García','diego_garcia@example.com',NULL,NULL,NULL),(17,23,'emma_dubois','Emma','Dubois','emma_dubois@example.com',NULL,NULL,NULL),(18,24,'hao_li','Hao','Li','hao_li@example.com',NULL,NULL,NULL),(19,25,'jing_liu','Jing','Liu','jing_liu@example.com',NULL,NULL,NULL),(20,26,'lina_haddad','Lina','Haddad','lina_haddad@example.com',NULL,NULL,NULL),(21,27,'lucas_weber','Lucas','Weber','lucas_weber@example.com',NULL,NULL,NULL),(22,28,'mateo_silva','Mateo','Silva','mateo_silva@example.com',NULL,NULL,NULL),(23,29,'mehedi23','Mehedi','Hasan','mehedi23@example.com',NULL,NULL,NULL),(24,30,'meilin_zhou','Meilin','Zhou','meilin_zhou@example.com',NULL,NULL,NULL),(25,31,'nina_petrova','Nina','Petrova','nina_petrova@example.com',NULL,NULL,NULL),(26,32,'olivia_martin','Olivia','Martin','olivia_martin@example.com',NULL,NULL,NULL),(27,33,'sabbir101','Sabbir','Rahman','sabbir101@example.com',NULL,NULL,NULL),(28,34,'sakura_tanaka','Sakura','Tanaka','sakura_tanaka@example.com',NULL,NULL,NULL),(29,35,'tanvir99','Tanvir','Ahmed','tanvir99@example.com',NULL,NULL,NULL),(30,36,'wei_zhang','Wei','Zhang','wei_zhang@example.com',NULL,NULL,NULL),(31,37,'xinyi_wang','Xinyi','Wang','xinyi_wang@example.com',NULL,NULL,NULL),(32,38,'yifan_chen','Yifan','Chen','yifan_chen@example.com',NULL,NULL,NULL),(33,39,'makhartondotia','Makhar','Tondotia','makhar@tondotia.com',NULL,NULL,NULL),(34,40,'raju','Raju','raju','raju@hera.com',NULL,NULL,NULL),(35,41,'sham','Sham','Anuradha','sham@anuradha.com',NULL,NULL,NULL),(36,42,'kachrashet','Kachra','Shet','kachra@shet.com',NULL,NULL,NULL),(37,43,'Sharif','sharif','hossain','sharif@gmail.com','122537733',NULL,NULL),(38,45,'jean','Jean','Michel','abc@gmail.com',NULL,NULL,NULL);
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_address`
--

DROP TABLE IF EXISTS `user_address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_address` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `recipient_name` varchar(100) NOT NULL,
  `phone_number` varchar(32) NOT NULL,
  `country` varchar(100) NOT NULL,
  `province` varchar(100) DEFAULT NULL,
  `city` varchar(100) NOT NULL,
  `district` varchar(100) DEFAULT NULL,
  `street_address` varchar(255) NOT NULL,
  `postal_code` varchar(20) DEFAULT NULL,
  `is_default` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_address_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_address`
--

LOCK TABLES `user_address` WRITE;
/*!40000 ALTER TABLE `user_address` DISABLE KEYS */;
INSERT INTO `user_address` VALUES (1,4,'Md Mahamudul Hasan','01608284740','Bangladesh','Shandong','Chittagong','huangdao','Chittagong,Bangladesh','4360',1,'2026-12-11 16:40:05','2026-12-11 16:40:05');
/*!40000 ALTER TABLE `user_address` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-16  2:04:30
