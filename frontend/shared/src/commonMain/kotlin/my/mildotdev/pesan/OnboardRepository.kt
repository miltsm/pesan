package my.mildotdev.pesan

import auth.v1.OnboardService
import auth.v1.PasswordOnboardRequest
import auth.v1.PublicKeyOnboardRequest
import auth.v1.PublicKeyRequest
import auth.v1.VerifyOnboardPublicKeyRequest
import auth.v1.invoke
import device.v1.Device
import device.v1.invoke
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.encodeToByteString
import kotlinx.rpc.grpc.client.GrpcClient
import kotlinx.rpc.withService

class OnboardRepository(
    private val storeManager: StoreManager
) {
    // TODO: inject via hilt for android, default new instance if ios
    private val client = GrpcClient("localhost", 50051) {
        plaintext()
    }
    private val service = client.withService<OnboardService>()

    // TODO: complete this grpc call to onboard new user
    suspend fun createViaPassword(newHandle: String, setPassword: String, name: String? = null) {
        val request = PasswordOnboardRequest {
            userHandle = newHandle
            newPassword = setPassword.encodeToByteString()
            if (!name.isNullOrEmpty()) {
                displayName = name
            }
        }

        val response = service.passwordOnboard(request)
        // TODO: keep tokens in keychain and encrypted shared pref
        val token = response.userSession.accessToken
        storeManager.storeAccessToken(token)

        // TODO: keep other user info in room db
    }

    // NOTE: fetch passkey challenge
    suspend fun fetchPasskeyChallenge(newHandle: String, name: String? = null) =
        service.publicKeyOnboard(PublicKeyOnboardRequest{
            userHandle = newHandle
            if (!name.isNullOrEmpty()) {
                displayName = name
            }
        })

    // TODO: submit signed challenge for onboarding process to complete
    suspend fun createViaPasskey(pk: ByteString, newHandle: String) {
        service.verifyOnboardPublicKey(VerifyOnboardPublicKeyRequest{
            request = PublicKeyRequest{
                signed = pk
                userHandle = newHandle
                deviceInfo = Device{
                    name = "get mobile manufacturer and model"
                    platform = getPlatform().type
                    appVersion = getPlatform().appVersion
                }
            }
        })
    }
}