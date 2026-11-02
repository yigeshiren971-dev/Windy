package com.windy.app

import com.windy.app.core.action.ActionExecutor
import com.windy.app.core.action.ActionRecorder
import com.windy.app.core.action.Origin
import com.windy.app.core.action.execution
import com.windy.app.core.guard.OperationGuards
import com.windy.app.core.model.Part
import com.windy.app.core.record.RunSink
import com.windy.app.core.tool.ToolDispatcher
import com.windy.app.core.tool.ToolExecution

/** 设备测试里直接做一个工具调用:和产品一样经执行入口(不配确认关卡,不等锁屏)。 */
suspend fun ToolDispatcher.runAction(call: Part.ToolCall): ToolExecution =
    ActionExecutor(this, OperationGuards(), null, gate = {}, recorder = ActionRecorder(RunSink.NONE)).run(call, Origin.Model(0)).execution()
