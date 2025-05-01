package main;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import javax.swing.WindowConstants;

import netlib.NetLib;
import netlib.Node;

public class View {
	private final Board board;

	public View (Board b, Game game) {
		board = b;
		show();
	}

	private void show () {
		JFrame frame = new JFrame();
		Controls tetrisComp = new Controls(board);
		frame.setLayout(new BorderLayout());
		frame.add(tetrisComp, BorderLayout.CENTER);

		if (!Node.localReady) {
			int choice = JOptionPane.showConfirmDialog(null, "Start session?",
	                "Confirmation", JOptionPane.YES_NO_OPTION);
			
			if (choice == JOptionPane.NO_OPTION) {
				// Join session
				String ip = JOptionPane.showInputDialog("Enter address (default 127.0.0.1):");
				try {
					if (ip.isBlank())
						ip = "127.0.0.1";
					NetLib.Init(false, ip);
					NetLib.WaitUntilJoined();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			else {
				try {
					NetLib.Init(true, null);
					System.out.println("Connected to session");
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
		final JMenuBar bar = new JMenuBar();
		final JMenu file = new JMenu("File");
		final JMenuItem exit = new JMenuItem("Exit", 'X');
		exit.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed (ActionEvent e) {
				if (JOptionPane.showConfirmDialog(null, "Art thou sure?", "Confirm exit", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) System.exit(0);
			}
		});
		final JMenuItem restart = new JMenuItem("Restart", 'R');
		file.add(restart);
		file.addSeparator();
		file.add(exit);
		bar.add(file);
		frame.setJMenuBar(bar);

		frame.pack();
		frame.setVisible(true);
		frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

		final Action doOneStep = new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed (ActionEvent e) {
				try {
					NetLib.ProcessSelector();
				} catch (IOException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
				
				if (board.active) {
					if (board.screen != Board.SELECT_SCREEN) {
						board.tick();
					}
				} else frame.dispose();
				
				try {
					NetLib.Update();
				} catch (IOException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
			}
		};

		final Timer clockTimer = new Timer(16, doOneStep); // ~60 fps
		clockTimer.setCoalesce(true);
		clockTimer.start();

		restart.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed (ActionEvent e) {
				board.game.reset(board);
			}
		});
	}
}
