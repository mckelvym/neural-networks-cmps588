import gnu.getopt.Getopt;

public class Driver {

	private String prog_name = "Psearch";

	public static void main(String[] args){
		new Driver(args);
	}	
	
	Driver (String[] args){
		int c;
		boolean usage_error = false;
		Getopt g = new Getopt(prog_name, args, "1:2:3:4:b:e:E:h:i:m:n:r:s:S:vw:?");
		while ((c = g.getopt()) != -1 && !usage_error){
			switch(c){
			case '1':
				Params.training_input_filename = g.getOptarg();
				break;
			case '2':
				Params.training_output_filename = g.getOptarg();
				break;
			case '3':
				Params.testing_input_filename = g.getOptarg();
				break;
			case '4':
				Params.testing_output_filename = g.getOptarg();
				break;
			case 'b':
				Params.bp_A_start = Double.parseDouble(g.getOptarg());
				break;
			case 'e':
				Params.num_epochs = Integer.parseInt(g.getOptarg());
				break;
			case 'E':
				Params.epochs_per_recording = Integer.parseInt(g.getOptarg());
				break;
			case 'h':
				Params.num_hidden_units = Integer.parseInt(g.getOptarg());
				break;
			case 'i':
				Params.bp_A_inc = Double.parseDouble(g.getOptarg());
				break;
			case 'm':
				Params.enable_momentum = true;
				Params.momentum_value = Double.parseDouble(g.getOptarg());
				break;
			case 'n':
				Params.bp_A_num_sets = Integer.parseInt(g.getOptarg());
				break;
			case 'r':
				Params.runs_per_set = Integer.parseInt(g.getOptarg());
				break;
			case 's':
				Params.success_threshold = Double.parseDouble(g.getOptarg());
				break;
			case 'S':
				Params.sigmoid_steepness_value = Double.parseDouble(g.getOptarg());
			case 'v':
				Params.m_enable_gui = false;
				break;
			case 'w':
				Params.weights_range = Double.parseDouble(g.getOptarg());
				break;
			case '?':
				usage_error = true;
			default:
				usage_error = true;
			}
		}
		if(usage_error)
			print_usage();
		
		if (Params.m_enable_gui)
			new PsearchInterface(new Psearch());
		else
			new Psearch().start_psearch();
		
	}

	/**
	 * Command line argument usage information.
	 */
	public void print_usage(){
		System.out.println("Usage for " + prog_name + ":\n"
			+ "\t[-1 file]\t Training input file [" + Params.training_input_filename + "].\n"
			+ "\t[-2 file]\t Training output file [" + Params.training_output_filename + "].\n"
			+ "\t[-3 file]\t Testing input file [" + Params.testing_input_filename + "].\n"
			+ "\t[-4 file]\t Testing output file [" + Params.testing_output_filename + "].\n"
			+ "\t[-b #]\t\t BP start value for 'A' [" + Params.bp_A_start + "].\n"
			+ "\t[-e #]\t\t Max number of epochs [" + Params.num_epochs + "].\n"
			+ "\t[-E #]\t\t Number of epochs per recording (frequency of recording) [" + Params.epochs_per_recording + "].\n"
			+ "\t[-i #]\t\t BP increment value for 'A' [" + Params.bp_A_inc + "].\n"
			+ "\t[-h #]\t\t Number of hidden units [" + Params.num_hidden_units + "].\n"
			+ "\t[-m #]\t\t Use a momentum value when updating weights.\n"
			+ "\t[-n #]\t\t BP number of sets for 'A' [" + Params.bp_A_num_sets + "].\n"
			+ "\t[-r #]\t\t Runs per set [" + Params.runs_per_set + "].\n"
			+ "\t[-s #]\t\t Success threshold [" + Params.success_threshold + "].\n"
			+ "\t[-S #]\t\t Logistic sigmoid activation function steepness value [" + Params.sigmoid_steepness_value + "].\n"
			+ "\t[-v]\t\t Disable GUI, run in command line mode.\n"
			+ "\t[-w #]\t\t Weights range (will be +/- this number) [" + Params.weights_range + "].\n"			
		);
		System.exit(0);
	}
}
