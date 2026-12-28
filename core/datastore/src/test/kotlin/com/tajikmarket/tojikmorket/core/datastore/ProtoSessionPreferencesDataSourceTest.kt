package com.tajikmarket.tojikmorket.core.datastore

import androidx.datastore.core.DataStoreFactory
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.KeeperProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ProtoSessionPreferencesDataSourceTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun defaultsToTajikPersistsEnglishAndPreservesAcrossLogout() =
        runTest {
            val dataSource = createDataSource(this)

            assertEquals(AppLanguage.TAJIK, dataSource.appLanguageFlow.first())
            assertEquals(AppLanguage.TAJIK, dataSource.userSessionFlow.first().appLanguage)

            dataSource.saveTokens(accessToken = "access-123", refreshToken = "refresh-456")
            dataSource.saveKeeperProfile(
                KeeperProfile(
                    id = "keeper-1",
                    fullName = "Alisher Karimov",
                    shopName = "Shop 1",
                    phone = "+992900000001",
                    address = "Dushanbe",
                    isActive = true,
                    createdAt = "2026-10-01T08:00:00Z",
                ),
            )
            dataSource.setAppLanguage(AppLanguage.ENGLISH)

            assertEquals(AppLanguage.ENGLISH, dataSource.appLanguageFlow.first())
            assertEquals(AppLanguage.ENGLISH, dataSource.userSessionFlow.first().appLanguage)

            dataSource.clearAuthSession()

            val afterLogout = dataSource.userSessionFlow.first()
            assertFalse(afterLogout.isAuthenticated)
            assertNull(afterLogout.keeperProfile)
            assertEquals(AppLanguage.ENGLISH, afterLogout.appLanguage)
            assertEquals(AppLanguage.ENGLISH, dataSource.appLanguageFlow.first())
        }

    private fun createDataSource(scope: TestScope): ProtoSessionPreferencesDataSource {
        val dataStore =
            DataStoreFactory.create(
                serializer = UserSessionSerializer,
                scope = scope.backgroundScope,
                produceFile = { tempFolder.newFile("test_user_session.pb") },
            )
        return ProtoSessionPreferencesDataSource(
            dataStore = dataStore,
            tokenCryptoManager = FakeTokenCryptoManager(),
        )
    }

    private class FakeTokenCryptoManager : TokenCryptoManager {
        override fun encrypt(plainText: String): ByteArray = plainText.toByteArray(Charsets.UTF_8)

        override fun decrypt(cipherText: ByteArray): String = cipherText.toString(Charsets.UTF_8)
    }
}
