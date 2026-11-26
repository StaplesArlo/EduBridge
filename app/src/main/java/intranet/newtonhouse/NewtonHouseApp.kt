package intranet.newtonhouse

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import intranet.newtonhouse.data.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class NewtonHouseApp : Application() {

    @Inject
    lateinit var prefs: UserPreferences

    // Application-level scope for background tasks (like loading the token)
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        // Load the token into memory synchronously for the OkHttp interceptor
        appScope.launch {
            prefs.loadToken()
        }
    }
}