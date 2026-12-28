package com.tajikmarket.tojikmorket.core.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.google.protobuf.InvalidProtocolBufferException
import com.tajikmarket.tojikmorket.core.datastore.proto.UserSessionPreferences
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

internal class UserSessionSerializer
    @Inject
    constructor() : Serializer<UserSessionPreferences> {
        override val defaultValue: UserSessionPreferences = UserSessionPreferences.getDefaultInstance()

        override suspend fun readFrom(input: InputStream): UserSessionPreferences =
            try {
                UserSessionPreferences.parseFrom(input)
            } catch (exception: InvalidProtocolBufferException) {
                throw CorruptionException("Cannot read UserSessionPreferences proto.", exception)
            }

        override suspend fun writeTo(
            t: UserSessionPreferences,
            output: OutputStream,
        ) {
            t.writeTo(output)
        }
    }
