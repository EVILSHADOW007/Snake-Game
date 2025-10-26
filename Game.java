import javax.swing.JFrame;
import java.awt.EventQueue;

public class Game {

    public static void main(String[] args) {
        // Swing applications should run on the Event Dispatch Thread (EDT)
        EventQueue.invokeLater(() -> {
            // 1. Create the main game window (JFrame)
            JFrame frame = new JFrame("Java Snake Game");
            
            // 2. Add the GamePanel where all the game logic and drawing happens
            frame.add(new GamePanel());
            
            // 3. Set up the frame properties
            frame.setResizable(false);
            frame.pack(); // Sizes the frame so all contents are at their preferred size
            frame.setLocationRelativeTo(null); // Center the window
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Close on X
            frame.setVisible(true);
        });
    }
}