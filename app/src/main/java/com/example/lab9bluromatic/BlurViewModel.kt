package com.example.lab9bluromatic

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BlurViewModel : ViewModel() {

    private val _resultUri = MutableStateFlow<String?>(null)
    val resultUri = _resultUri.asStateFlow()


    fun startBlur(context: Context, imageUri: Uri, blurLevel: Int) {
        val workManager = WorkManager.getInstance(context)


        val input = workDataOf(
            "image_uri" to imageUri.toString(),
            "blur_level" to blurLevel
        )

        val request = OneTimeWorkRequestBuilder<BlurWorker>()
            .setInputData(input)
            .build()

        workManager.enqueueUniqueWork(
            "blur_work",
            ExistingWorkPolicy.REPLACE,
            request
        )


        viewModelScope.launch {
            workManager.getWorkInfoByIdLiveData(request.id).observeForever { info ->
                if (info != null && info.state == WorkInfo.State.SUCCEEDED) {
                    val out = info.outputData.getString("blurred_uri")
                    _resultUri.value = out // may be null if worker failed to write, view will handle null
                } else if (info != null && info.state.isFinished && info.state != WorkInfo.State.SUCCEEDED) {
                    // ensure we clear previous result on failure
                    _resultUri.value = null
                }
            }
        }
    }
}
