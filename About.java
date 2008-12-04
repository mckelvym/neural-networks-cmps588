import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;

public class About extends JDialog
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	About(){
		this.setLayout(new GridBagLayout());
		
		JLabel info = new JLabel();
		JButton close = new JButton("Close");
		
		info.setText(About.getInfo("<br/>"));
		
		GuiUtils.addToGridBagLayout(this, info, 0, 0, 1, 4);
		GuiUtils.addToGridBagLayout(this, close, 0, 4, 1, 1);
		
		this.pack();
		GuiUtils.centerOnScreen(this);
		this.setVisible(true);
		
		close.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				dispose();
			}
		});
	}
	
	static public String getInfo(String line_separator){
		String info = new String();
		
		if (line_separator.equals("<br/>"))
			info += ("<html><pre>");
		
		info += ("APP_VERSION:     " + Params.APP_VERSION + line_separator);
		info += ("DATE_STRING:     " + Params.DATE_STRING + line_separator);
		info += ("java.version:    " + System.getProperty("java.version") + line_separator);
		info += ("os.version:      " + System.getProperty("os.name") + " " + System.getProperty("os.version") + line_separator);
		info += ("java.vm.version: " + System.getProperty("java.vm.version") + line_separator);
		info += ("java.vm.name:    " + System.getProperty("java.vm.name") + line_separator);
		info += ("user.dir:        " + System.getProperty("user.dir") + line_separator);
		info += ("user.home:       " + System.getProperty("user.home") + line_separator);
		info += ("user.name:       " + System.getProperty("user.name") + line_separator);
		info += ("file.separator:  " + System.getProperty("file.separator") + line_separator);
		info += ("path.separator:  " + System.getProperty("path.separator") + line_separator);
		info += ("java.class.path: " + System.getProperty("java.class.path") + line_separator);

		if (line_separator.equals("<br/>"))
			info += ("</pre></html>");
		
		return info;
	}
}
