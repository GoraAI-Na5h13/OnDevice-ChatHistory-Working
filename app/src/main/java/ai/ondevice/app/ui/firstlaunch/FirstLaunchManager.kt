/*
 * Copyright 2025 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package ai.ondevice.app.ui.firstlaunch

import android.content.Context
import android.util.Log
import ai.ondevice.app.data.BuiltInTaskId
import ai.ondevice.app.data.ModelDownloadStatusType
import ai.ondevice.app.ui.modelmanager.ModelManagerViewModel

private const val TAG = "FirstLaunchManager"

/**
 * Handles first launch experience - auto-downloads default model
 */
object FirstLaunchManager {
    
    /**
     * Check if user needs first-launch setup (auto-download model)
     * Returns true if a model download was triggered
     */
    fun checkAndTriggerFirstLaunch(
        context: Context,
        modelManagerViewModel: ModelManagerViewModel,
        onComplete: () -> Unit
    ): Boolean {
        val tasks = modelManagerViewModel.uiState.value.tasks
        val chatTask = tasks.find { it.id == BuiltInTaskId.LLM_CHAT } ?: return false
        
        // Check if user already has any downloaded models
        val hasDownloadedModel = chatTask.models.any { model ->
            val status = modelManagerViewModel.uiState.value.modelDownloadStatus[model.name]
            status?.status == ModelDownloadStatusType.SUCCEEDED
        }
        
        if (hasDownloadedModel) {
            Log.d(TAG, "User already has downloaded models")
            onComplete()
            return false
        }
        
        // Find the best model for chat (usually Gemma3-1B-IT)
        val defaultModel = chatTask.models.firstOrNull { 
            it.bestForTaskIds.contains(BuiltInTaskId.LLM_CHAT)
        } ?: chatTask.models.firstOrNull()
        
        if (defaultModel == null) {
            Log.e(TAG, "No models available for chat task")
            onComplete()
            return false
        }
        
        Log.d(TAG, "Triggering auto-download for model: ${defaultModel.name}")
        
        // Trigger download
        modelManagerViewModel.downloadModel(chatTask, defaultModel)
        
        return true
    }
}
