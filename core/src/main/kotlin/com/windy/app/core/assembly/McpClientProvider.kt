package com.windy.app.core.assembly

import com.windy.app.core.cap.mcp.McpCapability
import com.windy.app.core.cap.mcp.McpConnection
import com.windy.app.core.run.RunSpec

internal class McpClientProvider(private val connection: McpConnection) : CapabilityProvider {
    override val id: String = "mcp:${connection.endpoint.serverId}"
    override fun open(spec: RunSpec) = McpCapability(connection, id)
}
