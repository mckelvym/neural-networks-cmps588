import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class PsearchInterface extends JFrame implements Runnable
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private PsearchInterface me;
	
	private Psearch m_psearch;
	private FileChooser m_fc_training_input;
	private FileChooser m_fc_training_output;
	private FileChooser m_fc_testing_input;
	private FileChooser m_fc_testing_output;

	private TextAndLabel m_tl_success_threshold;
	private TextAndLabel m_tl_num_hidden_units;
	private TextAndLabel m_tl_runs_per_set;
	private TextAndLabel m_tl_epochs_per_recording;
	private TextAndLabel m_tl_num_epochs;
	private TextAndLabel m_tl_weights_range;
	private TextAndLabel m_tl_bp_A_start;
	private TextAndLabel m_tl_bp_A_inc;
	private TextAndLabel m_tl_bp_A_num_sets;
	private TextAndLabel m_tl_sigmoid_steepness;	
	private TextAndLabel m_tl_momentum_value;
	
	private JCheckBox m_use_momentum;

	private JButton m_quit_button;
	private JButton m_start_button;
	
	private JProgressBar m_progress_bar;
	
	PsearchInterface (Psearch psearch)
	{
		super ("Parameter Search");
		me = this;
		m_psearch = psearch;
		m_quit_button = new JButton("Quit");
		m_start_button = new JButton("Start");
		m_progress_bar = new JProgressBar(0, Params.bp_A_num_sets);
		m_progress_bar.setStringPainted(true);
		m_progress_bar.setBorderPainted(true);
		m_progress_bar.setForeground(Color.blue);
		m_progress_bar.setSize(m_progress_bar.getSize().width*2, m_progress_bar.getSize().width);
		
		setupFileInputComponents();
		setupParamComponents();
		setupMenuBar();
		
		m_quit_button.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e)
			{
				System.exit(0);
			}
		});
		m_start_button.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e)
			{
				update_params();
				if (!Params.run_psearch){
					Params.run_psearch = true;
					m_start_button.setEnabled(false);
					m_progress_bar.setMaximum(Params.bp_A_num_sets);
					m_psearch.start_psearch();
				}
			}
		});
		m_use_momentum.addItemListener(new ItemListener(){
			public void itemStateChanged(ItemEvent e)
			{
				Object source = e.getItemSelectable();
				if (source == m_use_momentum){
					Params.enable_momentum = !Params.enable_momentum;
				}
			}
		});
		
		int base_x = 0;
		int base_y = 0;
		this.setLayout (new GridBagLayout());
		GuiUtils.addToGridBagLayout(this, m_fc_training_input.m_button, base_x, base_y, 1, 1);
		GuiUtils.addToGridBagLayout(this, m_fc_training_input.m_text, base_x+1, base_y, 3, 1);
		GuiUtils.addToGridBagLayout(this, m_fc_training_output.m_button, base_x+4, base_y, 1, 1);
		GuiUtils.addToGridBagLayout(this, m_fc_training_output.m_text, base_x+5, base_y, 3, 1);
		base_y++;
		GuiUtils.addToGridBagLayout(this, m_fc_testing_input.m_button, base_x, base_y, 1, 1);
		GuiUtils.addToGridBagLayout(this, m_fc_testing_input.m_text, base_x+1, base_y, 3, 1);
		GuiUtils.addToGridBagLayout(this, m_fc_testing_output.m_button, base_x+4, base_y, 1, 1);
		GuiUtils.addToGridBagLayout(this, m_fc_testing_output.m_text, base_x+5, base_y, 3, 1);
		base_y++;
		GuiUtils.addToGridBagLayout(this, m_tl_runs_per_set.m_label, base_x, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_runs_per_set.m_text, base_x+2, base_y, 1, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_num_epochs.m_label, base_x+3, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_num_epochs.m_text, base_x+5, base_y, 1, 1);
		base_y++;
		GuiUtils.addToGridBagLayout(this, m_tl_epochs_per_recording.m_label, base_x, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_epochs_per_recording.m_text, base_x+2, base_y, 1, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_success_threshold.m_label, base_x+3, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_success_threshold.m_text, base_x+5, base_y, 1, 1);
		base_y++;
		GuiUtils.addToGridBagLayout(this, m_tl_num_hidden_units.m_label, base_x, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_num_hidden_units.m_text, base_x+2, base_y, 1, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_weights_range.m_label, base_x+3, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_weights_range.m_text, base_x+5, base_y, 1, 1);
		base_y++;
		GuiUtils.addToGridBagLayout(this, m_tl_bp_A_start.m_label, base_x, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_bp_A_start.m_text, base_x+2, base_y, 1, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_bp_A_inc.m_label, base_x+3, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_bp_A_inc.m_text, base_x+5, base_y, 1, 1);
		base_y++;
		GuiUtils.addToGridBagLayout(this, m_tl_bp_A_num_sets.m_label, base_x, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_bp_A_num_sets.m_text, base_x+2, base_y, 1, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_sigmoid_steepness.m_label, base_x+3, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_sigmoid_steepness.m_text, base_x+5, base_y, 1, 1);		
		base_y++;
		GuiUtils.addToGridBagLayout(this, m_use_momentum, base_x, base_y, 3, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_momentum_value.m_label, base_x+3, base_y, 2, 1);
		GuiUtils.addToGridBagLayout(this, m_tl_momentum_value.m_text, base_x+5, base_y, 1, 1);
		base_y++;
		GuiUtils.addToGridBagLayout(this, m_quit_button, base_x, base_y, 3, 1);
		GuiUtils.addToGridBagLayout(this, m_start_button, base_x+3, base_y, 3, 1);
		base_y++;
		GuiUtils.addToGridBagLayout(this, m_progress_bar, base_x, base_y, 6, 1);		
		
		this.pack();
		GuiUtils.centerOnScreen(this);
		this.setVisible (true);
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);	
		new Thread(this).start();
	}
	
	public void run() {
		while(true){
			if (Params.run_psearch){
				if (Params.bp_A_curr_set == 0){
					m_progress_bar.setIndeterminate(true);
				}
				else{
					if (m_progress_bar.isIndeterminate())
						m_progress_bar.setIndeterminate(false);
					m_progress_bar.setValue(Params.bp_A_curr_set);	
				}							
			}
			else{
				if (!m_start_button.isEnabled())
					m_start_button.setEnabled(true);
				if (m_progress_bar.isIndeterminate())
					m_progress_bar.setIndeterminate(false);
				m_progress_bar.setValue(0);
			}
			try{
				Thread.sleep(100);
			}
			catch(InterruptedException e){}
		}
	}

	private void setupMenuBar ()
	{
		JMenuBar menu_bar = new JMenuBar();

		JMenu menu_options = new JMenu("Options");
		JMenuItem menu_options_exit = new JMenuItem("Exit");
		menu_options.add(menu_options_exit);
		
		JMenu menu_about = new JMenu("About");
		JMenuItem menu_about_systeminfo = new JMenuItem("SystemInfo");
		menu_about.add(menu_about_systeminfo);
		
		menu_bar.add(menu_options);
		menu_bar.add(menu_about);
		
		this.setJMenuBar(menu_bar);

		menu_options_exit.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				System.exit(0);
			}
		});
		
		menu_about_systeminfo.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				new About();
			}
		});
	}
	
	private void setupFileInputComponents(){
		m_fc_training_input = new FileChooser("Training Input", Params.training_input_filename);
		m_fc_training_output = new FileChooser("Training Output", Params.training_output_filename);
		m_fc_testing_input = new FileChooser("Testing Input", Params.testing_input_filename);
		m_fc_testing_output = new FileChooser("Testing Output", Params.testing_output_filename);
		
		m_fc_training_input.m_button.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e)
			{
				int return_val = m_fc_training_input.showDialog(me);
				if (return_val == JFileChooser.APPROVE_OPTION)
				{
					Params.training_input_filename = 
						m_fc_training_input.getFilename();
					update_gui();
				}
			}
		});
		m_fc_training_output.m_button.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e)
			{
				int return_val = m_fc_training_output.showDialog(me);
				if (return_val == JFileChooser.APPROVE_OPTION)
				{
					Params.training_output_filename = 
						m_fc_training_output.getFilename();
					update_gui();
				}
			}
		});
		m_fc_testing_input.m_button.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e)
			{
				int return_val = m_fc_testing_input.showDialog(me);
				if (return_val == JFileChooser.APPROVE_OPTION)
				{
					Params.testing_input_filename = 
						m_fc_testing_input.getFilename();
					update_gui();
				}
			}
		});
		m_fc_testing_output.m_button.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e)
			{
				int return_val = m_fc_testing_output.showDialog(me);
				if (return_val == JFileChooser.APPROVE_OPTION)
				{
					Params.testing_output_filename = 
						m_fc_testing_output.getFilename();
					update_gui();
				}
			}
		});
	}
	
	private void setupParamComponents()
	{
		m_tl_success_threshold = new TextAndLabel("Success threshold:", Params.success_threshold);
		m_tl_num_hidden_units = new TextAndLabel("Hidden units:", Params.num_hidden_units);
		m_tl_runs_per_set = new TextAndLabel("Runs per set:", Params.runs_per_set);
		m_tl_epochs_per_recording = new TextAndLabel("Epochs per recording:", Params.epochs_per_recording);
		m_tl_num_epochs = new TextAndLabel("Max epochs:", Params.num_epochs);
		m_tl_weights_range = new TextAndLabel("Weights range:", Params.weights_range);
		m_tl_bp_A_start = new TextAndLabel("BP 'A' start val:", Params.bp_A_start);
		m_tl_bp_A_inc = new TextAndLabel("BP 'A' increment:", Params.bp_A_inc);
		m_tl_bp_A_num_sets = new TextAndLabel("BP 'A' # sets:", Params.bp_A_num_sets);
		m_tl_sigmoid_steepness = new TextAndLabel("Sigmoid Steepness Factor:", Params.sigmoid_steepness_value);
		m_use_momentum = new JCheckBox("Use Momentum", Params.enable_momentum);
		m_tl_momentum_value = new TextAndLabel("Momentum Value", Params.momentum_value);
	}
	
	private void update_gui()
	{
		m_fc_training_input.setText(Params.training_input_filename);
		m_fc_training_output.setText(Params.training_output_filename);
		m_fc_testing_input.setText(Params.testing_input_filename);
		m_fc_testing_output.setText(Params.testing_output_filename);
	}
	
	private void update_params()
	{
		Params.success_threshold = m_tl_success_threshold.getDouble();
		Params.num_hidden_units = m_tl_num_hidden_units.getInteger();
		Params.runs_per_set = m_tl_runs_per_set.getInteger();
		Params.epochs_per_recording = m_tl_epochs_per_recording.getInteger();
		Params.num_epochs = m_tl_num_epochs.getInteger();
		Params.weights_range = m_tl_weights_range.getDouble();
		Params.bp_A_start = m_tl_bp_A_start.getDouble();
		Params.bp_A_inc = m_tl_bp_A_inc.getDouble();
		Params.bp_A_num_sets = m_tl_bp_A_num_sets.getInteger();
		Params.sigmoid_steepness_value = m_tl_sigmoid_steepness.getDouble();
		Params.momentum_value = m_tl_momentum_value.getDouble();
	}
	
	private class TextAndLabel
	{
		public JLabel m_label;
		public JTextField m_text;
		
		TextAndLabel(String label_text, String field_text)
		{
			m_label = new JLabel(label_text);
			m_text = new JTextField(15);
			m_text.setText(field_text);
		}
		
		TextAndLabel(String label_text, double field_text)
		{
			m_label = new JLabel(label_text);
			m_text = new JTextField(15);
			m_text.setText(Double.toString(field_text));
		}
		
		TextAndLabel(String label_text, int field_text)
		{
			m_label = new JLabel(label_text);
			m_text = new JTextField(15);
			m_text.setText(Integer.toString(field_text));
		}
		
		void setText(String text){
			m_text.setText(text);
		}
		
		String getString()
		{
			return m_text.getText();
		}
		
		Double getDouble()
		{
			return Double.parseDouble(m_text.getText());
		}
		
		Integer getInteger()
		{
			return Integer.parseInt(m_text.getText());
		}
	}
	
	private class FileChooser
	{
		public JTextField m_text;
		public JFileChooser m_chooser;
		public JButton m_button;
		
		FileChooser(String button_text, String field_text)
		{
			m_text = new JTextField(15);
			m_text.setText(field_text);
			m_chooser = new JFileChooser();
			m_button = new JButton(button_text);
		}		
		
		void setText(String text){
			m_text.setText(text);
		}
		
		String getFilename(){
			return m_chooser.getSelectedFile().getName();
		}
		
		int showDialog(Component parent){
			return m_chooser.showOpenDialog(parent);
		}
	}
}
