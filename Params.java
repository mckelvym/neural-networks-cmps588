import java.io.PrintStream;
import java.text.DecimalFormat;
import java.util.Date;

public class Params {

	static public boolean m_enable_gui = true;
	static final PrintStream cout = System.out; // console out
	static final String APP_VERSION = "Param Search Engine 18Sept04";
	static final String DATE_STRING = new Date().toString();
	
	static final DecimalFormat run_formatter = new DecimalFormat("000");  // run number formatter
	static final DecimalFormat epoch_formatter = new DecimalFormat("00000"); // epoch number formatter
	static final DecimalFormat error_formatter = new DecimalFormat("0.000"); // mse formatter
	
	// training and testing inputs and desired outputs
	static double[][] training_inputs; // training inputs [# of input features][# of trials in training epoch]
	static double[][] testing_inputs; // testing inputs [# of input features][# of trials in testing epoch]
	static double[][] training_desired_outputs; // training desired outputs [# of output units ][# of trials in training epoch]
	static double[][] testing_desired_outputs; // testing desired outputs [# of output units ][# of trials in testing epoch]
	static double[][][] w1Initial; // initial vals for input wt layer [# of hiddens][# of inputs][# of runs]
	static double[][] bw1Initial; // initial vals for input bias wt layer [# hiddens][# runs]
	static double[][][] w2Initial; // initial vals for output wt layer [# of outputs][# of hiddens][# of runs]
	static double[][] bw2Initial; // initial vals for output bias wt layer [# outputs][# runs]
	
	// data storage
	static int[] reached_finish_criterion; // for each run, records whether it reached the finish criterion as 0 or 1
	static int[] finish_epochs; // for each run, if reached finish criterion, records epoch; otherwise, records 0
	
	// the structure of the data sets control the number of input and output units.
	static String   training_input_filename =  "2parOddInputs.txt"; //
	static String  training_output_filename = "2parOddOutputs.txt"; //
	static String    testing_input_filename =  "2parOddInputs.txt"; // testing data
	static String   testing_output_filename = "2parOddOutputs.txt"; //
	
	// subdirectory names
	static String main_results_directory = "currentRun"; // directory name to put simulation results
	static String simulation_data_directory = "simulationData"; // subdir to put summary data files
	static String initial_conditions_directory = "initialWtsBiases"; // subdir to put initial condition files
	// analysis programs
	static String plot_MSEmeansEbars = "plot_MSEmeansEbars.m";
	static String plot_MSEinidividual = "plot_MSEindividualRuns.m";
	static String plot_1DPsearch = "plot_1DPsearch.m";
	//  static String plot_mfe = "plot_mfe.m";
	
	// simulation parameters
	static int num_input_units = 0;  // equals  input.length,  # of input units; initialized in loadIO()
	static int num_output_units = 0;  // equals output.length, # of output units; initialized in loadIO()
	static int training_trials_per_epoch = 0; // input[0].length is # of trials in training epoch
	static int testing_trials_per_epoch = 0; // tinput[0].length is # of trials in testing epoch
	static long seed_value = 50; // Seed for IC weights.  Seed for noise will be twice this.
	static double success_threshold = 0.1;
	static int num_hidden_units = 4; // # of hidden units
	static int runs_per_set = 20; // # of simulation runs in a set
	static int epochs_per_recording = 1; // if value is 100, then record data every 100 epochs
	static int num_epochs = 400; // # of epochs
	static double weights_range = 0.2; // initializes wts to values in [-wtsRange, wtsRange]
	
	// BP
	static DecimalFormat  BP_param_formatter = new DecimalFormat("0.00");  // for A param in BP; must accomodate values used
	static double bp_A_start = .12;
	static double bp_A_inc = .02;
	static int bp_A_num_sets = 10; // Params
	static int bp_A_curr_set = 0;
	
	static double sigmoid_steepness_value = 4.0;
	
	static boolean enable_momentum = false;
	static double momentum_value = 0.9;
	static boolean run_psearch = false;
}
