package app;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class MusicPlayer {
    private static MediaPlayer player;
    //стартира музиката
    public static void playMusic() {
        Media media = new Media(
                MusicPlayer.class.getResource("view/gameFinal.mp3").toExternalForm()
        );

        player = new MediaPlayer(media);
        player.setCycleCount(MediaPlayer.INDEFINITE);
        player.setVolume(0.5);
        player.play();
    }
}

