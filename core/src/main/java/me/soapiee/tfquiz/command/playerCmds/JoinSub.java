package me.soapiee.tfquiz.command.playerCmds;

import lombok.Getter;
import me.soapiee.tfquiz.TFQuiz;
import me.soapiee.tfquiz.games.Game;
import me.soapiee.tfquiz.games.enums.AddPlayerResult;
import me.soapiee.tfquiz.games.enums.GameState;
import me.soapiee.tfquiz.utils.Message;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class JoinSub extends AbstractPlayerSub {

    @Getter private final String IDENTIFIER = "join";

    public JoinSub(TFQuiz main) {
        super(main, "tfquiz.player.join", 1, 2);
    }

    // /game join <gameID>
    @Override
    public void execute(CommandSender sender, String label, String[] args) {
        if (!checkRequirements(sender, label, args)) return;
        Player player = (Player) sender;
        UUID uuid = player.getUniqueId();

        if (gameManager.getGame(uuid) != null) {
            sendMessage(player, messageManager.get(Message.GAMENOTNULL));
            return;
        }

        Game gameToJoin = null;
        if (args.length == 1) gameToJoin = findAnyGame(player);
        if (args.length == 2) gameToJoin = findSpecifiedGame(player, args[1]);

        if (gameToJoin == null) return;
        AddPlayerResult result = gameToJoin.getPlayerHandler().addPlayer(uuid);

        switch (result) {
            case NOT_SURVIVAL:
                sendMessage(player, messageManager.get(Message.GAMEINVALIDGAMEMODE));
                return;
            case GAME_CLOSED:
                sendMessage(player, messageManager.get(Message.GAMEINVALIDSTATE));
                return;
            case GAME_FULL:
                sendMessage(player, messageManager.get(Message.GAMEFULL));
                return;
            case SUCCESS:
                sendMessage(player, messageManager.getWithPlaceholder(Message.GAMEJOIN, gameToJoin));
        }
    }


    @Override
    public List<String> getTabCompletions(String[] args) {
        return new ArrayList<>();
    }

    private Game findAnyGame(Player player) {
        if (gameManager.getGames().isEmpty()) {
            sendMessage(player, messageManager.get(Message.GAMENOGAMES));
            return null;
        }

        if (gameManager.getGames().size() == 1) {
            return gameManager.getGames().get(0);
        }

        for (Game game : gameManager.getGames()) {
            //Check game is in pre-startup
            GameState state = game.getState();
            if (state == GameState.CLOSED || state == GameState.LIVE) continue;

            //Check game isnt full
            int maxPlayers = game.getMaxPlayers();
            int currentPlayers = gamePlayerManager.getAllPlayers(game.getIdentifier()).size();

            if (currentPlayers < maxPlayers) return game;
        }

        return null;
    }

    private Game findSpecifiedGame(Player player, String input) {
        int gameID = validateGameID(player, input);
        if (gameID == -1) return null;

        return validateGame(player, gameID);
    }

    private int validateGameID(Player player, String input) {
        int gameID;
        try {
            gameID = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            sendMessage(player, messageManager.get(Message.GAMEINVALIDGAMEID));
            return -1;
        }

        return gameID;
    }

    private Game validateGame(Player player, int gameID) {
        Game gameToJoin = gameManager.getGame(gameID);

        if (gameToJoin == null) {
            sendMessage(player, messageManager.get(Message.GAMEINVALIDGAMEID));
        }

        return gameToJoin;
    }

}
