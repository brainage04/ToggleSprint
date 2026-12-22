package io.github.brainage04.togglesprint.command

import net.minecraft.command.CommandBase
import net.minecraft.command.ICommandSender
import net.minecraft.util.BlockPos
import net.minecraftforge.client.ClientCommandHandler

/** A command that runs on the client, in any world and on any server. */
class ClientCommand(
    private val name: String,
    private val complete: (Array<String>) -> List<String> = { emptyList() },
    private val execute: (Array<String>) -> Unit,
) : CommandBase() {
    fun register() {
        ClientCommandHandler.instance.registerCommand(this)
    }

    override fun getCommandName() = name

    override fun getCommandUsage(sender: ICommandSender) = "/$name"

    override fun getRequiredPermissionLevel() = 0

    override fun processCommand(sender: ICommandSender, args: Array<String>) = execute(args)

    override fun addTabCompletionOptions(sender: ICommandSender, args: Array<String>, pos: BlockPos) = complete(args)
}
