import java.util.*;
import java.io.*;

import javax.swing.JOptionPane;

public class Psearch implements Runnable
{
	static File main_results_directory = null;
	static File simulation_data_directory = null;
	static File initial_conditions_directory = null;
	
	Psearch ()
	{
	}

	public void run(){
		printSystemInfo();
		String algToRun = "BP";

		loadIO(Params.training_input_filename, Params.training_output_filename, Params.testing_input_filename, Params.testing_output_filename);
		Params.reached_finish_criterion = new int[Params.runs_per_set];
		Params.finish_epochs  = new int[Params.runs_per_set];

		main_results_directory = new File(Params.main_results_directory + algToRun);
		simulation_data_directory = new File(main_results_directory,     Params.simulation_data_directory);
		initial_conditions_directory = new File(main_results_directory,       Params.initial_conditions_directory);
		main_results_directory.mkdir();
		simulation_data_directory.mkdir();
		initial_conditions_directory.mkdir();
		copyFileToDirectory(  Params.plot_MSEmeansEbars, simulation_data_directory);
		copyFileToDirectory( Params.plot_MSEinidividual, simulation_data_directory);
		copyFileToDirectory(      Params.plot_1DPsearch, simulation_data_directory);
		//    copyFileToDirectory(            plot_mfe, simDataDir);

		// Creates initial wts and biases: one file for each run, each w/ 4 lines.
		gen_initial_wts_biases();
		loadInitialWtsAndBiases();

		if (algToRun.equals("BP")) 	collect_BP_data();
	}
	
	public void start_psearch()
	{
		new Thread(this).start();
	}
	
	static void printSystemInfo()
	{
		Params.cout.print(About.getInfo("\n"));
	}

	// initializes wts to values in interval [-0.1, 0.1]
	// Creates 20 files, each with four lines.
	//    1st line: initial wts for layer 1 (input wts)
	//    2nd line: initial wts for layer 2 (output layer)
	//    3rd line: initial biases for layer 1
	//    4th line: initial biases for layer 2
	// if range is 1.0 then wts fall in range [-1.0, 1.0]
	//             0.2 then wts fall in range [-0.2, 0.2]
	static void gen_initial_wts_biases()
	{
		Random rand = new Random(Params.seed_value);
		for (int run =0 ; run < Params.runs_per_set; run++) {
			String   fileName = "IC" + run + ".txt";
			try {
				BufferedWriter writer = new BufferedWriter(new FileWriter(new File(initial_conditions_directory, fileName)));
				writer.write("w1  = ["); // wts for layer 1
				for (int h = 0; h < Params.num_hidden_units; h++) {
					for (int i = 0; i < Params.num_input_units; i++)
						writer.write((-Params.weights_range + 2*Params.weights_range*rand.nextDouble()) + " ");
					writer.write(";");}

				writer.write("] \nw2  = [");
				for (int o = 0; o < Params.num_output_units; o++) { // wts for layer 2
					for (int h = 0; h < Params.num_hidden_units; h++)
						writer.write((-Params.weights_range + 2*Params.weights_range*rand.nextDouble())+" ");
					writer.write(";");}
				writer.write("] \n");

				writer.write("bw1 = [");
				for (int h = 0; h < Params.num_hidden_units; h++) // biases for layer 1
					writer.write((-Params.weights_range + 2*Params.weights_range*rand.nextDouble())+" ");
				writer.write(";] \n");

				writer.write("bw2 = [");
				for (int o = 0; o < Params.num_output_units; o++) // biases for layer 2
					writer.write((-Params.weights_range + 2*Params.weights_range*rand.nextDouble())+" ");
				writer.write(";] \n");
				writer.close();
			}
			catch (IOException e) {
				Params.cout.println("Error creating" + fileName);
			}
		}
	}

	static void copyFileToDirectory(String fileName, File directory)
	{
		try {
			BufferedReader reader = new BufferedReader(new FileReader(fileName));
			File          newFile = new File(directory, fileName);
			BufferedWriter writer = new BufferedWriter (new FileWriter(newFile));
			String line = reader.readLine();
			while (line != null) {
				writer.write(line + "\n");
				line = reader.readLine();}
			writer.close();
			reader.close();
		}
		catch (java.io.IOException e) {
			Params.cout.println("IO error in copyFileToDirectory()");
		}
	}

	// loadIO() must be run before loadInitialWtsAndBiases()
	static void loadInitialWtsAndBiases()
	{
		Params.w1Initial  = new double[Params.num_hidden_units][Params.num_input_units][Params.runs_per_set];
		Params.w2Initial  = new double[Params.num_output_units][Params.num_hidden_units][Params.runs_per_set];
		Params.bw1Initial = new double[Params.num_hidden_units][Params.runs_per_set];
		Params.bw2Initial = new double[Params.num_output_units][Params.runs_per_set];

		for (int n=0; n < Params.runs_per_set; n++) {
			try {
				String   fileName = "IC"+n+".txt";
				File   icDataFile = new File(initial_conditions_directory, fileName);
				BufferedReader reader = new BufferedReader(new FileReader(icDataFile));
				String weights = reader.readLine();
				weights=weights.substring(weights.indexOf("[")+1,weights.indexOf("]")-1);
				StringTokenizer st1 = new StringTokenizer(weights,";");
				for (int h = 0; h <  Params.num_hidden_units; h++) {
					StringTokenizer st2=new StringTokenizer(st1.nextToken()," ");
					for (int i=0; i < Params.num_input_units; i++) {
						Params.w1Initial[h][i][n]=Double.parseDouble(st2.nextToken());
						Params.cout.println("" + Params.w1Initial[h][i][n]);
					}
				}
				Params.cout.println("Finished echoing first-layer weights.");

				weights = reader.readLine();
				weights = weights.substring(weights.indexOf("[")+1,weights.indexOf("]")-1);
				st1 = new StringTokenizer(weights,";");
				for (int o = 0; o < Params.num_output_units; o++) {
					StringTokenizer st2 = new StringTokenizer(st1.nextToken()," ");
					for (int h=0; h < Params.num_hidden_units; h++)
						Params.w2Initial[o][h][n]=Double.parseDouble(st2.nextToken());}

				weights = reader.readLine();
				weights=weights.substring(weights.indexOf("[")+1,weights.indexOf("]")-1);
				st1 = new StringTokenizer(weights,";");
				StringTokenizer st2=new StringTokenizer(st1.nextToken()," ");
				for (int h = 0; h < Params.num_hidden_units; h++)
					Params.bw1Initial[h][n]=Double.parseDouble(st2.nextToken());

				weights = reader.readLine();
				weights=weights.substring(weights.indexOf("[")+1,weights.indexOf("]")-1);
				st1 = new StringTokenizer(weights,";");
				st2 = new StringTokenizer(st1.nextToken()," ");
				for (int o = 0; o < Params.num_output_units; o++)
					Params.bw2Initial[o][n] = Double.parseDouble(st2.nextToken());

				reader.close();
			}
			catch (IOException e){
				Params.cout.println("Error loading IC"+n+".txt");
			}
		}
	}

	//==== loadIO()
	// sets the values of the variables: n_of_input_dims,
	//                                   n_of_output_units,
	//                                   n_of_trn_trials_in_epoch
	//                                   n_of_tst_trials_in_epoch
	// creates and sets matrices:
	//      input   -- holds the inputs for all the trials in a training epoch
	//      output  -- holds the desired output for all the trials in a training epoch
	//      tinput  -- holds the inputs for all the trials in a testing epoch
	//      toutput -- holds the desired output for all the trials in a testing epoch
	// File format:
	//    1st line: initial wts for layer 1 (input wts)
	//    2nd line: initial wts for layer 2 (output layer)
	//    3rd line: initial biases for layer 1
	//    4th line: initial biases for layer 2
	static void loadIO (String trnInput, String trnDout,
			    		String tstInput, String tstDout)
	{
		try {
			getInputDimsFromTrnData(trnInput); // sets n_of_input_dims
			getOutputDimsAndEpochSizeFromTrnData(trnDout); // sets n_of_output_units and n_of_trn_trials_in_epoch

			Params.training_inputs  = new double[  Params.num_input_units][Params.training_trials_per_epoch];
			Params.training_desired_outputs = new double[Params.num_output_units][Params.training_trials_per_epoch];

			getEpochSizeFromTstData(tstDout); // sets n_of_tst_trials_in_epoch
			Params.testing_inputs  = new double[  Params.num_input_units][Params.testing_trials_per_epoch];
			Params.testing_desired_outputs = new double[Params.num_output_units][Params.testing_trials_per_epoch];

			//Read Training
			StringTokenizer st;
			BufferedReader  reader = new BufferedReader(new FileReader(trnInput));
			BufferedReader oreader = new BufferedReader(new FileReader(trnDout));
			for (int t = 0; t < Params.training_trials_per_epoch; t++) {
				st = new StringTokenizer(reader.readLine(), ",");
				for (int i=0; i < Params.num_input_units; i++)
					Params.training_inputs[i][t] = Double.parseDouble(st.nextToken());
				st = new StringTokenizer(oreader.readLine(), ",");
				for (int i=0; i < Params.num_output_units; i++)
					Params.training_desired_outputs[i][t] = Double.parseDouble(st.nextToken());
			}
			oreader.close();
			reader.close();

			//Read Testing
			reader = new BufferedReader(new FileReader(tstInput));
			oreader = new BufferedReader(new FileReader(tstDout));
			for (int t = 0; t < Params.testing_trials_per_epoch; t++) {
				st = new StringTokenizer(reader.readLine(), ",");
				for (int i = 0; i < Params.num_input_units; i++)
					Params.testing_inputs[i][t] = Double.parseDouble(st.nextToken());
				st = new StringTokenizer(oreader.readLine(), ",");
				for (int i = 0; i < Params.num_output_units; i++)
					Params.testing_desired_outputs[i][t] = Double.parseDouble(st.nextToken());
			}
			oreader.close();
			reader.close();

			Params.cout.println("input: "+Params.training_inputs.length+" units "+Params.training_inputs[0].length+" trials");
			Params.cout.println("output: "+Params.training_desired_outputs.length+" units "+Params.training_desired_outputs[0].length+" trials");
			Params.cout.println("tinput: "+Params.testing_inputs.length+" units "+Params.testing_inputs[0].length+" trials");
			Params.cout.println("toutput: "+Params.testing_desired_outputs.length+" units "+Params.testing_desired_outputs[0].length+" trials");}

		catch(IOException e) {
			System.out.println("Error reading input files");
		}
	}

	//===== start loadIO() helpers
	// Opens file and reads a line.
	// Assumes a comma separates tokens. Counts the tokens.
	// The StringTokenizer class is described on p. 472 of  Gosling
	static void getInputDimsFromTrnData (String filename) throws IOException
	{
		BufferedReader reader = new BufferedReader(new FileReader(filename));
		StringTokenizer st = new StringTokenizer(reader.readLine(),",");
		reader.close();
		Params.num_input_units = st.countTokens();
	}

	static void getOutputDimsAndEpochSizeFromTrnData (String filename) throws IOException
	{
		BufferedReader reader = new BufferedReader(new FileReader(filename));
		StringTokenizer st = new StringTokenizer(reader.readLine(),","); // file must have one line
		Params.num_output_units = st.countTokens();
		// start computing the number of training trials in an epoch
		Params.training_trials_per_epoch = 1; // 1st line has been read
		while(reader.readLine()!=null)	Params.training_trials_per_epoch++;
		reader.close();
	}

	static void getEpochSizeFromTstData(String filename) throws IOException
	{
		BufferedReader reader = new BufferedReader(new FileReader(filename));
		reader.readLine(); // file must have one line
		Params.testing_trials_per_epoch = 1; // 1st line has been read
		while (reader.readLine()!=null)
			Params.testing_trials_per_epoch++;
		reader.close();
	}

	//========================================= end loadIO() helpers
	static void collect_BP_data()
	{
		String finishEpFilename = "BPfinishEpoch"+".m";
		String finishBoolFilename = "BPfinishBoolean"+".m";
		String A_param_values = "BP_A_params.m";
		try {
			BufferedWriter finishEpWriter = writerFromDirectoryAndFilename(simulation_data_directory, finishEpFilename);
			BufferedWriter finishBoolWriter = writerFromDirectoryAndFilename(simulation_data_directory, finishBoolFilename);
			BufferedWriter a_param_valuesWriter = writerFromDirectoryAndFilename(simulation_data_directory, A_param_values);
			finishEpWriter.write("n_of_runs          = " +           Params.runs_per_set + "\n");
			finishEpWriter.write("n_of_epochs        = " +           Params.num_epochs + "\n");
			finishEpWriter.write("algorithm          = 'BP'\n");
			finishEpWriter.write("\nfinishEpochMatrix = [\n");
			finishBoolWriter.write("\nfinishBooleanMatrix = [\n");
			a_param_valuesWriter.write("\nA_param_values = [\n");
			double bp_A = Params.bp_A_start; // sweep through 1D param space
			for (Params.bp_A_curr_set = 0; Params.bp_A_curr_set < Params.bp_A_num_sets; Params.bp_A_curr_set++) {
				new BPengine(bp_A);
				writeMatrixRowReplaceZeros(finishEpWriter, Params.finish_epochs);
				writeMatrixRow(finishBoolWriter, Params.reached_finish_criterion);
				a_param_valuesWriter.write(Params.BP_param_formatter.format(bp_A)+";\n");
				bp_A += Params.bp_A_inc;
				Params.cout.println("Just finished set " + (Params.bp_A_curr_set+1) + " out of " + Params.bp_A_num_sets + ".");
			}
			Params.bp_A_curr_set = 0;
			writeTrailerAndClose(finishEpWriter, "finishEpochMatrix");
			writeTrailerAndClose(finishBoolWriter, "finishBooleanMatrix");
			writeTrailerAndClose(a_param_valuesWriter, "A_param_values");
		}
		catch (IOException e) {
			Params.cout.println("Error in Psearch::collect_BP_data");
		}
		Params.run_psearch = false;
		Params.cout.println("Done with calculation.");
		JOptionPane.showMessageDialog(null, "Done with calculation.");
	}

	static BufferedWriter writerFromDirectoryAndFilename (File directory, String filename) throws java.io.IOException
	{
		File file = new File(directory, filename);
		BufferedWriter writer = new BufferedWriter (new FileWriter(file));
		return writer;
	}

	static void writeTrailerAndClose (BufferedWriter writer, String closingString) throws java.io.IOException
	{
		writer.write("]; % end " + closingString);
		writer.close();
	}

	static void writeMatrixRow (BufferedWriter writer, int[] arrayName) throws java.io.IOException
	{
		for (int i = 0; i < arrayName.length; i++)
			writer.write(" " + arrayName[i]);
		writer.write(";\n");
	}

	static void writeMatrixRowReplaceZeros (BufferedWriter writer, int[] arrayName) throws java.io.IOException
	{
		for (int i = 0; i < arrayName.length; i++)
			if (arrayName[i] == 0)
				writer.write(" " + Params.num_epochs);
			else
				writer.write(" " + arrayName[i]);
		writer.write(";\n");
	}
}
