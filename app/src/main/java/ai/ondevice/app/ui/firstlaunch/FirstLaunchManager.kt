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

import android.app.Activity
import android.content.Context
import android.util.Log
import ai.ondevice.app.data.BuiltInTaskId
import ai.ondevice.app.data.Model
import ai.ondevice.app.data.ModelDownloadStatusType
import ai.ondevice.app.data.Task
import ai.ondevice.app.ui.modelmanager.ModelManagerViewModel

private const val TAG = "FirstLaunchManager"

/**
 * Handles first launch experience - triggers OAuth and auto-downloads default model
 */
object FirstLaunchManager {
    
    /**
     * Check if user needs first-launch setup
     * Returns the default model and task if auto-download should be triggered
     */
    fun getDefaultModelForFirstLaunch(
        modelManagerViewModel: ModelManagerViewModel
    ): Pair<Task, Model>? {
        val tasks = modelManagerViewModel.uiState.value.tasks
        val chatTask = tasks.find { it.id == BuiltInTaskId.LLM_CHAT } ?: return null
        
        // Check if user already has any downloaded models
        val hasDownloadedModel = chatTask.models.any { model ->
            val status = modelManagerViewModel.uiState.value.modelDownloadStatus[model.name]
            status?.status == ModelDownloadStatusType.SUCCEEDED
        }
        
        if (hasDownloadedModel) {
            Log.d(TAG, "User already has downloaded models")
            return null
        }
        
        // Find the best model for chat (usually Gemma3-1B-IT)
        val defaultModel = chatTask.models.firstOrNull { 
            it.bestForTaskIds.contains(BuiltInTaskId.LLM_CHAT)
        } ?: chatTask.models.firstOrNull()
        
        if (defaultModel == null) {
            Log.e(TAG, "No models available for chat task")
            return null
        }
        
        Log.d(TAG, "Default model for first launch: ${defaultModel.name}")
        return Pair(chatTask, defaultModel)
    }
    
    /**
     * Trigger OAuth authentication and then download
     */
    fun triggerOAuthAndDownload(
        activity: Activity,
        modelManagerViewModel: ModelManagerViewModel,
        task: Task,
        model: Model
    ) {
        Log.d(TAG, "Triggering OAuth for model: ${model.name}")
        
        // This will trigger the OAuth flow
        // After OAuth succeeds, it will automatically download the model
        modelManagerViewModel.requestTokenForModel(
            activity = activity,
            model = model,
            task = task
        )
    }
}
