package com.example.mycredman

import android.content.Context
import java.security.KeyPair

object MyCredentialDataManager {

    data class Credential(
        val rpid: String,
        val serviceName: String = rpid,
        val credentialId: ByteArray,
        val userHandle: ByteArray = byteArrayOf(),
        val displayName: String = "",
        val keyPair: KeyPair? = null,
        val keyAlias: String = ""
    )

    fun save(context: Context, credential: Credential) {
        val db = PasskeyDatabase.getDatabase(context)
        db.passkeyDao().insert(
            PasskeyEntity(
                rpId = credential.rpid,
                credentialId = credential.credentialId,
                userName = credential.displayName,
                keyAlias = credential.keyAlias
            )
        )
    }

    fun load(context: Context, rpid: String): MutableList<Credential> {
        val db = PasskeyDatabase.getDatabase(context)
        return db.passkeyDao().getPasskeysByRpId(rpid).map {
            Credential(
                rpid = it.rpId,
                credentialId = it.credentialId,
                displayName = it.userName,
                keyAlias = it.keyAlias
            )
        }.toMutableList()
    }

    fun loadAll(context: Context): MutableList<Credential> {
        val db = PasskeyDatabase.getDatabase(context)
        return db.passkeyDao().getAllPasskeys().map {
            Credential(
                rpid = it.rpId,
                credentialId = it.credentialId,
                displayName = it.userName,
                keyAlias = it.keyAlias
            )
        }.toMutableList()
    }

    fun load(context: Context, rpid: String, credentialId: ByteArray): Credential? {
        val db = PasskeyDatabase.getDatabase(context)
        val it = db.passkeyDao().getPasskey(rpid, credentialId) ?: return null
        return Credential(
            rpid = it.rpId,
            credentialId = it.credentialId,
            displayName = it.userName,
            keyAlias = it.keyAlias
        )
    }

    fun delete(context: Context, rpid: String, credentialId: ByteArray) {
        val db = PasskeyDatabase.getDatabase(context)
        db.passkeyDao().deletePasskey(rpid, credentialId)
    }
}
