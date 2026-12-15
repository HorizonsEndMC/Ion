package net.horizonsend.ion.server.command.starship.ai

import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.Default
import co.aikar.commands.annotation.Description
import net.horizonsend.ion.common.extensions.information
import net.horizonsend.ion.server.command.SLCommand
import net.horizonsend.ion.server.features.ai.reward.AIRewardCap
import org.bukkit.entity.Player

@CommandAlias("sinklimit")
object SinkLimitCommand : SLCommand() {
	@Default
	@Description("Shows your AI sinking limit")
	fun onSinkLimit(sender: Player) {
		val score = AIRewardCap.getScore(sender)
		val rewardPercent = "%.0f".format(AIRewardCap.getPenalty(sender) * 100)

		sender.information(
			"Sink limit: $score/${AIRewardCap.MAX_SCORE} points, AI rewards at $rewardPercent%. Resets on server restart."
		)
	}
}
