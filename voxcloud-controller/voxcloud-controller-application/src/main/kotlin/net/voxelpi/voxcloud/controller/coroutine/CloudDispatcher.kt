package net.voxelpi.voxcloud.controller.coroutine

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlin.coroutines.CoroutineContext

class CloudDispatcher : CoroutineDispatcher() {

    val executor = CloudExecutor()

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        executor.execute(block)
    }
}
