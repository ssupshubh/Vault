<div align="center">
  <img src="playstore-icon.png" width="150" alt="Vault App Icon">
  <h1>Vault 🔐</h1>
  <p><b>A local-first, hardware-backed Android 14 Credential Manager and FIDO2 Passkey Provider.</b></p>
</div>

---

## Overview
Vault is a privacy-centric, offline password and passkey manager. Built entirely with Jetpack Compose and leveraging Android's modern Credential Manager APIs, it securely stores WebAuthn credentials using Room Database and native device hardware binding. 

Unlike traditional managers that rely on cloud synchronization, Vault is engineered for users who require absolute control over their cryptographic keys.

## Technical Foundation
This project serves as a practical reference implementation for the new **Android 14 Credential Management API**. The core credential provider lifecycle and passkey (FIDO2) integration logic were built in accordance with Google's official security guidelines on [Integrating Credential Manager](https://developer.android.com/training/sign-in/credential-provider).

## Screenshots
<div align="center">
  <img src="vault.jpeg" width="250px" alt="Vault Main Dashboard">
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="vault_steps.jpeg" width="250px" alt="Vault Instructions">
</div>

## Core Features
* **Offline-First:** No cloud sync, no remote servers. Your keys stay strictly on your device.
* **Modern Architecture:** A clean, reactive UI built 100% in Kotlin and Jetpack Compose.
* **System Integration:** Natively hooks into Android 14's Credential Provider Service.
* **Zero-Trust UI:** Hardened against state-leakage and UUID exposure during the FIDO2/WebAuthn handshake.

## 📥 Download & Try it Out!
Want to test the app without building it from source? 

You can download the latest pre-compiled Android `APK` directly from the **[Releases](../../releases)** section on the right side of this page. 

Download it, install it on your device, and let me know how the local FIDO2 handshake works for you! If you run into any bugs or have ideas for improvements, please drop a note in the Issues tab.

## 🤝 Let's Build Together
I am actively exploring the local-first security space and always open to new ideas, insights, and architectural discussions. 

If you have suggestions, spot a vulnerability, or want to build upon this foundation:
* Feel free to **fork** the repository and experiment!
* Open an **issue** or submit a **pull request**.
* 📬 Reach out to me directly at: **[shubhamrr080@gmail.com](mailto:shubhamrr080@gmail.com)**

## License & Attribution
This project is licensed under the **GPLv3 License** - see the `LICENSE` file for details.

*Third-Party Notices:*
* The foundational FIDO2 WebAuthn boilerplate for this project was adapted from Kosuke Koiwai's credential manager template (MIT License). The architecture has since been completely rewritten to support secure, offline-first intents.
* Vault App Icon: 'Lock Alt 16' by Dazzle UI (CC Attribution License).