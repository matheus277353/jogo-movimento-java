package graficos;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

public class Game extends Canvas implements Runnable {

	public static JFrame frame;
	private Thread thread;
	private boolean isRunning = true;

	private final int WIDTH = 192;
	private final int HEIGHT = 108;
	private final int SCALE = 5;

	private BufferedImage background;
	private BufferedImage image;

	private Spritesheet sheet;
	private BufferedImage[] wolfFrames;

	// Posição do personagem
	private int x = WIDTH / 2 - 32;
	private int speed = 2;

	// Controle de animação
	private int currentFrame = 0;
	private int frameCount = 0;
	private int maxFrames = 8;

	// Controle de teclas
	private boolean movingLeft = false;
	private boolean movingRight = false;
	private boolean facingLeft = false;

	// ── Integração com PokeAPI ───────────────────────────────────────────────
	private String pokemonName = "CARREGANDO...";

	public Game() {

		// Busca o nome do Pokémon em background (não trava o jogo)
		new Thread(() -> {
			ApiClient api = new ApiClient();
			pokemonName = api.fetchPokemonName(25); // 25 = Pikachu
		}).start();

		try {
			background = ImageIO.read(getClass().getResource("/background.png"));
		} catch (IOException e) {
			e.printStackTrace();
		}

		sheet = new Spritesheet("/Walk.png");

		wolfFrames = new BufferedImage[11];
		wolfFrames[0]  = sheet.getSprite(0,    0, 128, 128);
		wolfFrames[1]  = sheet.getSprite(128,   0, 128, 128);
		wolfFrames[2]  = sheet.getSprite(256,   0, 128, 128);
		wolfFrames[3]  = sheet.getSprite(384,   0, 128, 128);
		wolfFrames[4]  = sheet.getSprite(512,   0, 128, 128);
		wolfFrames[5]  = sheet.getSprite(640,   0, 128, 128);
		wolfFrames[6]  = sheet.getSprite(768,   0, 128, 128);
		wolfFrames[7]  = sheet.getSprite(896,   0, 128, 128);
		wolfFrames[8]  = sheet.getSprite(1024,  0, 128, 128);
		wolfFrames[9]  = sheet.getSprite(1152,  0, 128, 128);
		wolfFrames[10] = sheet.getSprite(1280,  0, 128, 128);

		this.setPreferredSize(new Dimension(WIDTH * SCALE, HEIGHT * SCALE));

		// ── Listener de teclado ──────────────────────────────────────────────
		this.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_LEFT  || e.getKeyCode() == KeyEvent.VK_A) {
					movingLeft  = true;
					facingLeft  = true;
				}
				if (e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) {
					movingRight = true;
					facingLeft  = false;
				}
			}

			@Override
			public void keyReleased(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_LEFT  || e.getKeyCode() == KeyEvent.VK_A) movingLeft  = false;
				if (e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) movingRight = false;
			}
		});
		// ────────────────────────────────────────────────────────────────────

		frame = new JFrame("Nuuuuu ze.... a panela Garro na Muranga do Frisquila");
		initFrame();

		image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
	}

	public void initFrame() {
		frame.add(this);
		frame.setResizable(false);
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setVisible(true);
		this.requestFocus(); // garante que o Canvas receba o foco do teclado
	}

	public synchronized void start() {
		thread = new Thread(this);
		isRunning = true;
		thread.start();
	}

	public synchronized void stop() {
		isRunning = false;
		try {
			thread.join();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	public static void main(String args[]) {
		Game game = new Game();
		game.start();
	}

	public void tick() {
		// ── Movimentação controlada pelo jogador ─────────────────────────────
		boolean moving = false;

		if (movingLeft) {
			x -= speed;
			moving = true;
			if (x < -64) x = -64; // limite esquerdo
		}
		if (movingRight) {
			x += speed;
			moving = true;
			if (x > WIDTH) x = WIDTH; // limite direito
		}
		// ────────────────────────────────────────────────────────────────────

		// Avança os frames de animação só quando estiver se movendo
		if (moving) {
			frameCount++;
			if (frameCount >= maxFrames) {
				frameCount = 0;
				currentFrame++;
				if (currentFrame >= wolfFrames.length) {
					currentFrame = 0;
				}
			}
		} else {
			// Personagem parado — trava no frame 0 (idle)
			currentFrame = 0;
			frameCount = 0;
		}
	}

	public void render() {
		BufferStrategy bs = this.getBufferStrategy();
		if (bs == null) {
			this.createBufferStrategy(3);
			return;
		}

		Graphics g = image.getGraphics();

		g.setColor(new Color(19, 19, 19));
		g.fillRect(0, 0, WIDTH, HEIGHT);

		/* Renderização do jogo */
		g.drawImage(background, 0, 0, WIDTH, HEIGHT, null);

		int wolfWidth  = 64;
		int wolfHeight = 64;
		int wolfY = HEIGHT - wolfHeight;

		// ── Flip horizontal quando virado para esquerda ──────────────────────
		Graphics2D g2d = (Graphics2D) g;
		if (facingLeft) {
			// Espelha o sprite horizontalmente
			g2d.drawImage(wolfFrames[currentFrame],
					x + wolfWidth, wolfY,   // destino x inicial (deslocado)
					x,            wolfY + wolfHeight, // destino x final (invertido)
					0, 0, 128, 128, null);
		} else {
			g2d.drawImage(wolfFrames[currentFrame], x, wolfY, wolfWidth, wolfHeight, null);
		}
		// ────────────────────────────────────────────────────────────────────

		// ── Exibe o nome do Pokémon (PokeAPI) acima do personagem ─────────────
		Font font = new Font("Arial", Font.BOLD, 7);
		g2d.setFont(font);
		FontMetrics fm = g2d.getFontMetrics();
		int textWidth = fm.stringWidth(pokemonName);
		int textX = x + (wolfWidth / 2) - (textWidth / 2);
		int textY = wolfY - 3;
		// sombra
		g2d.setColor(Color.BLACK);
		g2d.drawString(pokemonName, textX + 1, textY + 1);
		// texto
		g2d.setColor(new Color(255, 220, 50));
		g2d.drawString(pokemonName, textX, textY);
		// ────────────────────────────────────────────────────────────────────

		g.dispose();

		/***/
		g = bs.getDrawGraphics();
		g.drawImage(image, 0, 0, WIDTH * SCALE, HEIGHT * SCALE, null);
		bs.show();
		g.dispose();
	}

	public void run() {
		long lastTime = System.nanoTime();
		double amountOfTicks = 60.0;
		double ns = 1000000000 / amountOfTicks;
		double delta = 0;
		int frames = 0;
		double timer = System.currentTimeMillis();

		while (isRunning) {
			long now = System.nanoTime();
			delta += (now - lastTime) / ns;
			lastTime = now;
			if (delta >= 1) {
				tick();
				render();
				frames++;
				delta--;
			}

			if (System.currentTimeMillis() - timer >= 1000) {
				System.out.println("FPS:" + frames);
				frames = 0;
				timer += 1000;
			}
		}

		stop();
	}
}
