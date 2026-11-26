package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.CreateNoticeDto
import intranet.newtonhouse.data.remote.dto.NoticeDto
import intranet.newtonhouse.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class NoticesViewModel @Inject constructor(
    private val api: EduBridgeApi,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _notices = MutableStateFlow<List<NoticeDto>>(emptyList())
    val notices: StateFlow<List<NoticeDto>> = _notices

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory

    private val _isPosting = MutableStateFlow(false)
    val isPosting: StateFlow<Boolean> = _isPosting

    private val _postFeedback = MutableStateFlow<String?>(null)
    val postFeedback: StateFlow<String?> = _postFeedback

    fun loadNotices() {
        _isLoading.value = true
        _postFeedback.value = null

        viewModelScope.launch {
            try {
                val token = prefs.getAccessToken()
                if (token.isNullOrBlank()) {
                    _postFeedback.value = "Not logged in"
                    _isLoading.value = false
                    return@launch
                }

                val response = api.getNotices("Bearer $token")
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    _notices.value = body.data.orEmpty()
                } else {
                    _postFeedback.value = body?.message ?: "Failed to load notices (HTTP ${response.code()})"
                }
            } catch (e: IOException) {
                _postFeedback.value = "Cannot reach server. Check connection."
            } catch (e: Exception) {
                _postFeedback.value = e.message ?: "Failed to load notices"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun postNotice(title: String, description: String, author: String) {
        if (title.isBlank() || description.isBlank()) {
            _postFeedback.value = "Title and description are required."
            return
        }

        _isPosting.value = true
        _postFeedback.value = null

        viewModelScope.launch {
            try {
                val token = prefs.getAccessToken()
                if (token.isNullOrBlank()) {
                    _postFeedback.value = "Not logged in"
                    _isPosting.value = false
                    return@launch
                }

                val request = CreateNoticeDto(
                    noticeName = title.trim(),
                    description = description.trim()
                )

                val response = api.createNotice("Bearer $token", request)
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    _postFeedback.value = "Notice published successfully."
                    // Refresh the list
                    loadNotices()
                } else {
                    _postFeedback.value = body?.message ?: "Failed to publish notice (HTTP ${response.code()})"
                }
            } catch (e: IOException) {
                _postFeedback.value = "Cannot reach server. Check connection."
            } catch (e: Exception) {
                _postFeedback.value = e.message ?: "Failed to publish notice"
            } finally {
                _isPosting.value = false
            }
        }
    }

    fun clearFeedback() {
        _postFeedback.value = null
    }
}