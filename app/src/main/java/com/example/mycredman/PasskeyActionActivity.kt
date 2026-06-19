package com.example.mycredman

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.CreatePublicKeyCredentialResponse
import androidx.credentials.GetCredentialResponse
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.credentials.provider.PendingIntentHandler
import androidx.credentials.exceptions.CreateCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.webauthn.AuthenticatorAssertionResponse
import androidx.credentials.webauthn.AuthenticatorAttestationResponse
import androidx.credentials.webauthn.FidoPublicKeyCredential
import androidx.credentials.webauthn.PublicKeyCredentialCreationOptions
import androidx.credentials.webauthn.PublicKeyCredentialRequestOptions
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.math.BigInteger
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.Signature
import java.security.interfaces.ECPublicKey
import java.security.spec.ECPoint
import java.util.UUID

class PasskeyActionActivity : AppCompatActivity() {

    private val EXTRA_KEY_ACCOUNT_ID = "com.example.mycredman.extra.EXTRA_KEY_ACCOUNT_ID"

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        var requestType by mutableStateOf("UNKNOWN")
        var createRequestJson by mutableStateOf("")
        var createCallingAppInfo by mutableStateOf<androidx.credentials.provider.CallingAppInfo?>(null)
        var createClientDataHash by mutableStateOf<ByteArray?>(null)
        var createAccountId by mutableStateOf<String?>(null)
        var domain by mutableStateOf("")
        var userName by mutableStateOf("")

        var getRequestJson by mutableStateOf("")
        var getOrigin by mutableStateOf("")
        var getPackageName by mutableStateOf("")
        var getClientDataHash by mutableStateOf<ByteArray?>(null)
        var passkeys by mutableStateOf<List<PasskeyEntity>>(emptyList())

        if (intent != null && intent.action == "com.example.mycredman.action.CREATE_PASSKEY") {
            requestType = "CREATE"
            val request = PendingIntentHandler.retrieveProviderCreateCredentialRequest(intent)
            createAccountId = intent.getStringExtra(EXTRA_KEY_ACCOUNT_ID)
            if (request != null && request.callingRequest is CreatePublicKeyCredentialRequest) {
                val publicKeyRequest = request.callingRequest as CreatePublicKeyCredentialRequest
                createRequestJson = publicKeyRequest.requestJson
                createCallingAppInfo = request.callingAppInfo
                createClientDataHash = publicKeyRequest.clientDataHash

                val creationOptions = PublicKeyCredentialCreationOptions(createRequestJson)
                domain = creationOptions.rp.name
                userName = creationOptions.user.displayName
            }
        } else if (intent != null && intent.action == "com.example.mycredman.action.GET_PASSKEY") {
            requestType = "GET"
            val getRequest = PendingIntentHandler.retrieveProviderGetCredentialRequest(intent)
            val publicKeyRequests = getRequest!!.credentialOptions as List<GetPublicKeyCredentialOption>

            val lenientJson = Json { ignoreUnknownKeys = true }
            val requestJsonObj = lenientJson.decodeFromString<GetPublicKeyCredentialRequestJson>(publicKeyRequests[0].requestJson)
            domain = requestJsonObj.rpId

            val rpid = domain
            
            val db = PasskeyDatabase.getDatabase(this)
            passkeys = db.passkeyDao().getPasskeysByRpId(rpid)

            getRequestJson = publicKeyRequests[0].requestJson
            getOrigin = CredmanUtils.appInfoToOrigin(getRequest.callingAppInfo!!)
            getPackageName = getRequest.callingAppInfo!!.packageName
            getClientDataHash = publicKeyRequests[0].requestData.getByteArray("androidx.credentials.BUNDLE_KEY_CLIENT_DATA_HASH")
        } else {
            finish()
            return
        }

        setContent {
            VaultTheme {
                if (requestType == "CREATE") {
                    PasskeyBottomSheet(onDismissRequest = { finish() }) {
                        CreatePasskeyScreen(
                            domain = domain,
                            userName = userName,
                            onContinue = {
                                createPasskey(createRequestJson, createCallingAppInfo, createClientDataHash, createAccountId)
                            }
                        )
                    }
                } else if (requestType == "GET") {
                    PasskeyBottomSheet(onDismissRequest = { finish() }) {
                        GetPasskeyScreen(
                            domain = domain,
                            accounts = passkeys,
                            onSelect = { selectedAccount ->
                                val keyStore = KeyStore.getInstance("AndroidKeyStore")
                                keyStore.load(null)
                                val privateKey = keyStore.getKey(selectedAccount.keyAlias, null) as PrivateKey
                                validatePasskey(
                                    getRequestJson,
                                    getOrigin,
                                    getPackageName,
                                    selectedAccount.userName.toByteArray(),
                                    selectedAccount.userName,
                                    selectedAccount.credentialId,
                                    privateKey,
                                    getClientDataHash
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    private fun createPasskey(
        requestJson: String,
        callingAppInfo: androidx.credentials.provider.CallingAppInfo?,
        clientDataHash: ByteArray?,
        accountId: String?
    ) {
        val request = PublicKeyCredentialCreationOptions(requestJson)

        val keyAlias = UUID.randomUUID().toString()
        val keyPairGen = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, "AndroidKeyStore")
        keyPairGen.initialize(
            KeyGenParameterSpec.Builder(keyAlias, KeyProperties.PURPOSE_SIGN)
                .setDigests(KeyProperties.DIGEST_SHA256)
                .setUserAuthenticationRequired(true)
                .setInvalidatedByBiometricEnrollment(true)
                .build()
        )
        val keyPair = keyPairGen.genKeyPair()

        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(keyPair.private)
        val cryptoObject = BiometricPrompt.CryptoObject(signature)

        val biometricPrompt = BiometricPrompt(
            this,
            this.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    val intentResult = Intent()
                    PendingIntentHandler.setCreateCredentialException(intentResult, CreateCredentialCancellationException(errString))
                    setResult(Activity.RESULT_CANCELED, intentResult)
                    finish()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    val intentResult = Intent()
                    PendingIntentHandler.setCreateCredentialException(intentResult, CreateCredentialCancellationException("Authentication failed"))
                    setResult(Activity.RESULT_CANCELED, intentResult)
                    finish()
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    val unlockedSignature = result.cryptoObject!!.signature!!

                    val credentialId = ByteArray(32)
                    SecureRandom().nextBytes(credentialId)
                    val rpid = request.rp.id

                    MyCredentialDataManager.save(this@PasskeyActionActivity, MyCredentialDataManager.Credential(
                        rpid = rpid,
                        serviceName = request.rp.name,
                        credentialId = credentialId,
                        displayName = request.user.displayName,
                        userHandle = request.user.id,
                        keyAlias = keyAlias
                    ))

                    val response = AuthenticatorAttestationResponse(
                        requestOptions = request,
                        credentialId = credentialId,
                        credentialPublicKey = getPublicKeyFromKeyPair(keyPair),
                        origin = CredmanUtils.appInfoToOrigin(callingAppInfo!!),
                        up = true, uv = true, be = true, bs = true,
                        packageName = callingAppInfo!!.packageName,
                        clientDataHash = clientDataHash
                    )

                    val credential = FidoPublicKeyCredential(rawId = credentialId, response = response, authenticatorAttachment = "platform")
                    val credentialJson = populateEasyAccessorFields(credential.json(), rpid, keyPair, credentialId)

                    val intentResult = Intent()
                    val createPublicKeyCredResponse = CreatePublicKeyCredentialResponse(credentialJson)

                    PendingIntentHandler.setCreateCredentialResponse(intentResult, createPublicKeyCredResponse)
                    setResult(Activity.RESULT_OK, intentResult)
                    finish()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Use your screen lock")
            .setSubtitle("Create passkey for ${request.rp.name}")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .setNegativeButtonText("Cancel")
            .build()
        biometricPrompt.authenticate(promptInfo, cryptoObject)
    }

    private fun populateEasyAccessorFields(json: String, rpid: String, keyPair: KeyPair, credentialId: ByteArray): String {
        val response = Json.decodeFromString<CreatePublicKeyCredentialResponseJson>(json)
        response.response.publicKeyAlgorithm = -7
        response.response.publicKey = CredmanUtils.b64Encode(keyPair.public.encoded)
        response.response.authenticatorData = getAuthData(rpid, credentialId, keyPair)
        return Json.encodeToString(response)
    }

    private fun getAuthData(rpid: String, credentialRawId: ByteArray, keyPair: KeyPair): String {
        val AAGUID = "00000000000000000000000000000000"
        val rpIdHash: ByteArray = MessageDigest.getInstance("SHA-256").digest(rpid.toByteArray())
        val flags: ByteArray = byteArrayOf(0x5d.toByte())
        val signCount: ByteArray = byteArrayOf(0x00, 0x00, 0x00, 0x00)
        val aaguid = AAGUID.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val credentialIdLength: ByteArray = byteArrayOf(0x00, credentialRawId.size.toByte())
        val credentialPublicKey: ByteArray = getPublicKeyFromKeyPair(keyPair)

        val retVal = rpIdHash + flags + signCount + aaguid + credentialIdLength + credentialRawId + credentialPublicKey
        return CredmanUtils.b64Encode(retVal)
    }

    fun validatePasskey(requestJson: String, origin: String, packageName: String, uid: ByteArray, username: String, credId: ByteArray, privateKey: PrivateKey, clientDataHash: ByteArray?) {
        val request = PublicKeyCredentialRequestOptions(requestJson)

        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(privateKey)
        val cryptoObject = BiometricPrompt.CryptoObject(signature)

        val biometricPrompt = BiometricPrompt(
            this,
            this.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    val intentResult = Intent()
                    PendingIntentHandler.setGetCredentialException(intentResult, GetCredentialCancellationException(errString))
                    setResult(Activity.RESULT_CANCELED, intentResult)
                    finish()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    val intentResult = Intent()
                    PendingIntentHandler.setGetCredentialException(intentResult, GetCredentialCancellationException("Authentication failed"))
                    setResult(Activity.RESULT_CANCELED, intentResult)
                    finish()
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    val unlockedSignature = result.cryptoObject!!.signature!!
                    
                    val response = AuthenticatorAssertionResponse(
                        requestOptions = request,
                        credentialId = credId,
                        origin = origin,
                        up = true, uv = true, be = true, bs = true,
                        userHandle = uid,
                        clientDataHash = clientDataHash
                    )

                    unlockedSignature.update(response.dataToSign())
                    response.signature = unlockedSignature.sign()

                    val credential = FidoPublicKeyCredential(rawId = credId, response = response, authenticatorAttachment = "platform")

                    val clientDataJSONb64 = getClientDataJSONb64(origin, CredmanUtils.b64Encode(request.challenge))
                    val delimiter = "response\":{"
                    val credentialJson = credential.json().substringBeforeLast(delimiter) + delimiter +
                            "\"clientDataJSON\":\"$clientDataJSONb64\"," +
                            credential.json().substringAfterLast(delimiter)

                    val intentResult = Intent()
                    val passkeyCredential = PublicKeyCredential(credentialJson)
                    PendingIntentHandler.setGetCredentialResponse(intentResult, GetCredentialResponse(passkeyCredential))
                    setResult(RESULT_OK, intentResult)
                    finish()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Use your screen lock")
            .setSubtitle("Use passkey for ${request.rpId}")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .setNegativeButtonText("Cancel")
            .build()
        biometricPrompt.authenticate(promptInfo, cryptoObject)
    }

    private fun getClientDataJSONb64(origin: String, challenge: String): String {
        val cleanedOrigin = origin.replace(Regex("/$"), "")
        val jsonString = "{\"type\":\"webauthn.get\",\"challenge\":\"$challenge\",\"origin\":\"$cleanedOrigin\",\"crossOrigin\":false}"
        return CredmanUtils.b64Encode(jsonString.toByteArray())
    }

    @Serializable
    private data class CreatePublicKeyCredentialResponseJson(
        val id: String,
        val rawId: String,
        val response: Response,
        val authenticatorAttachment: String?,
        val clientExtensionResults: EmptyClass = EmptyClass(),
        val type: String,
    ) {
        @Serializable
        data class Response(
            val clientDataJSON: String? = null,
            var authenticatorData: String? = null,
            val transports: List<String>? = arrayOf("internal").toList(),
            var publicKey: String? = null,
            var publicKeyAlgorithm: Long? = null,
            val attestationObject: String?
        )
        @Serializable
        class EmptyClass
    }

    @Serializable
    private data class GetPublicKeyCredentialRequestJson(val rpId: String = "")

    private fun getPublicKeyFromKeyPair(keyPair: KeyPair?): ByteArray {
        if (keyPair == null) return ByteArray(0)
        if (keyPair.public !is ECPublicKey) return ByteArray(0)

        val ecPubKey = keyPair.public as ECPublicKey
        val ecPoint: ECPoint = ecPubKey.w

        if (ecPoint.affineX.bitLength() > 256 || ecPoint.affineY.bitLength() > 256) return ByteArray(0)

        val byteX = bigIntToByteArray32(ecPoint.affineX)
        val byteY = bigIntToByteArray32(ecPoint.affineY)

        return "A5010203262001215820".chunked(2).map { it.toInt(16).toByte() }.toByteArray() +
                byteX +
                "225820".chunked(2).map { it.toInt(16).toByte() }.toByteArray() +
                byteY
    }

    private fun bigIntToByteArray32(bigInteger: BigInteger): ByteArray {
        var ba = bigInteger.toByteArray()
        if (ba.size < 32) ba = ByteArray(32) + ba
        return ba.copyOfRange(ba.size - 32, ba.size)
    }
}
