package menu;

import java.io.File;
import java.io.IOException;

public class FlipAllSprites {

    public static void main(String[] args) {
        File[] sprites = new File("external_memory/sprites").listFiles();
        if (sprites == null) {
            System.out.println("Sprites folder not found.");
            return;
        }
        new File("external_memory/mirrored_sprites").mkdirs();

        for (File sprite : sprites) {
            if (sprite.getName().toLowerCase().endsWith(".gif")) {
                try {
                    CreateNewPokemon.flipSprite(sprite.getPath(),
                            "external_memory/mirrored_sprites/" + sprite.getName());
                    System.out.println("Flipped " + sprite.getName());
                } catch (IOException e) {
                    System.out.println("Could not flip " + sprite.getName() + ": " + e.getMessage());
                }
            }
        }
    }
}