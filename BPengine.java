import java.io.*;

public class BPengine
{
	static final PrintStream cout = System.out; // console out
	double[][] a1, a2, ta1, ta2; // activations: hidden, output
	double[][] w1; //  input layer wts [# hiddens][# inputs]
	double[][] w2; // output layer wts [# outputs][# hiddens]
	double[]  bw1; //  input layer biases [# hiddens]
	double[]  bw2; // output layer biases [# outputs]
	double[][] d_minus_a, hid_unit_delta, out_unit_delta;
	double[] trn_E; // mse training error
	double[] tst_E; // mse  testing error
	double[] tst_pcntCorrect;
	double a_param;

	// collects data for one BP parameter configuration
	BPengine (double bp_A_param)
	{
		this.a_param = bp_A_param;
		allocateWeightAndBiasArrays ();
		trn_E = new double[1]; // mse training error
		tst_E = new double[1]; // mse testing error
		tst_pcntCorrect = new double[1];
		d_minus_a = new double[Params.num_output_units][Params.training_trials_per_epoch]; // desired minus actual
		hid_unit_delta = new double[Params.num_hidden_units][Params.training_trials_per_epoch]; // deltas for output units
		out_unit_delta = new double[Params.num_output_units][Params.training_trials_per_epoch]; // deltas for output units
		String BP_A_str = Params.BP_param_formatter.format(bp_A_param).replace('.','p');
		initFinishArrays ();
		try{
			String algStr = "BP";
			String mse_fn = algStr + "mseMatrixA"+BP_A_str+"B0p0"+".m"; // filename
			BufferedWriter    mseMatrixWriter = new_writer_in_dir_with_filename(Psearch.simulation_data_directory, mse_fn);
			writeCommentHeaderAndScalars(mseMatrixWriter, mse_fn, algStr, "training");
			mseMatrixWriter.write("\nmseMatrix = [\n");

			collect_Trn_DataForSet(mseMatrixWriter);

			mseMatrixWriter.write("]; % end mseMatrix");
			writeFinishArray(mseMatrixWriter, Params.reached_finish_criterion, "finishBooleans");
			writeFinishArray(mseMatrixWriter,    Params.finish_epochs,    "finishEpoch");
			mseMatrixWriter.close();
		}
		catch (IOException e){
			cout.println("Error in BPengine()");
		}
	}

	//==== collect_Trn_DataForSet
	void collect_Trn_DataForSet (BufferedWriter trnWriter)
	{
		for (int run = 0; run < Params.runs_per_set; run++){
			try{
				run(trnWriter, run);
				trnWriter.write(";\n");
			}
			catch (IOException e){
				cout.println("Error in BPengine::collect_Trn_DataForSet()");
			}
		}
	}

	//==== writeCommentHeaderAndScalars
	void writeCommentHeaderAndScalars (BufferedWriter writer,
					   String fileName,
					   String algorithm,
					   String typeOfData) throws IOException
	{
		writer.write("% Filename    : " + fileName + "\n");
		writer.write("% Problem     : " + Params.training_input_filename + "\n");
		writer.write("% Date        : " + Params.DATE_STRING + "\n");
		writer.write("% App version : " + Params.APP_VERSION + "\n");
		writer.write("% \n");
		writer.write("% Var names on this file:         alpha  ,        n_of_runs, n_of_epochs, \n");
		writer.write("%                         epochsPerRecording, successThreshold,    wtsRange, \n");
		writer.write("%                                  mseMatrix,   finishBooleans, finishEpoch\n");
		writer.write("\n");
		writer.write("filename           = " + "'" + fileName + "'" + "\n");
		writer.write("algorithm          = " + "'" + algorithm + "'" + "\n");
		writer.write("typeOfData         = " + "'" + typeOfData + "'" + "\n");
		writer.write("n_hid_units        = " + Params.num_hidden_units + "\n");
		writer.write("alpha              = " + a_param + "\n");
		writer.write("n_of_runs          = " + Params.runs_per_set + "\n");
		writer.write("n_of_epochs        = " + Params.num_epochs + "\n");
		writer.write("epochsPerRecording = " + Params.epochs_per_recording + "\n");
		writer.write("successThreshold   = " + Params.success_threshold + "\n");
		writer.write("wtsRange           = " + Params.weights_range + "\n");
	}

	//=================================================================================== end writeCommentHeaderAndScalars
	// used when training and testing data are equal
	void run (BufferedWriter mseWriterMatrixFmtWriter, int run) throws IOException
	{
		boolean finish = false;
		initializeWeights(run);

		for (int e = 0; e < Params.num_epochs; e++){
			doFFsweepOnTrainingData();    // sets: a1[][], a2[][]
			computeErrorOnTrainingData();
			computeOutputDeltas();
			computeHiddenDeltas();
			adjustFirstLayerWts();
			adjustSecondLayerWts();

			if (e % Params.epochs_per_recording == 0){
				doFFsweepOnTestingData();
				computeErrorOnTestingData();
				if ((0.9999 < tst_pcntCorrect[0]) &&
				    (tst_pcntCorrect[0] < 1.0001)) {
					finish = true;
					if (Params.finish_epochs[run] == 0) Params.finish_epochs[run] = e;}
				mseWriterMatrixFmtWriter.write(" "+Params.error_formatter.format(trn_E[0]));}}

		if (finish)
			Params.reached_finish_criterion[run] = 1;
		else
			Params.reached_finish_criterion[run] = 0;
	}

	//=================================================================================== end run
	//==== initializations
	void initializeWeights (int n)
	{
		for (int h = 0; h < Params.num_hidden_units; h++)
			bw1[h] = Params.bw1Initial[h][n];
		for (int o = 0; o < Params.num_output_units; o++)
			bw2[o] = Params.bw2Initial[o][n];
		for (int h = 0; h < Params.num_hidden_units; h++){
			for (int i = 0; i < Params.num_input_units; i++)
				w1[h][i] = Params.w1Initial[h][i][n];
			for (int o = 0; o < Params.num_output_units; o++)
				w2[o][h] = Params.w2Initial[o][h][n];
		}
	}

	//================================================================================= end initializations
	// sets values of a1[][] and a2[][]
	// perform feedforward sweep on training data
	void doFFsweepOnTrainingData ()
	{
		do_generic_FF_sweep(Params.training_inputs, Params.training_trials_per_epoch,
				    a1, bw1, w1,
				    a2, bw2, w2);
	}

	// sets values of ta1[][] and ta2[][]
	// perform feedforward sweep on testing data
	void doFFsweepOnTestingData ()
	{
		do_generic_FF_sweep(Params.testing_inputs, Params.testing_trials_per_epoch,
				    ta1, bw1, w1,
				    ta2, bw2, w2);
	}

	//================================================================================= end FF sweeps
	// sets values of trn_E, trn_pcntCorrect, d_minus_a[o][t]
	void computeErrorOnTrainingData ()
	{
		double      ssError = 0.0;
		double successCount = 0.0;
		for (int t=0; t < Params.training_trials_per_epoch; t++) {
			for (int o = 0; o < Params.num_output_units; o++) {
				double desiredMinusObserved  = Params.training_desired_outputs[o][t] - a2[o][t]; // <===
				d_minus_a[o][t]       = desiredMinusObserved;
				ssError              += desiredMinusObserved * desiredMinusObserved;
				if (Math.abs(d_minus_a[o][t]) < Params.success_threshold) successCount++;}}
		double total_responses = (double)(Params.num_output_units * Params.training_trials_per_epoch);
		trn_E[0]           =      ssError / total_responses;
	}

	// sets values of tst_E and tst_pcntCorrect
	void computeErrorOnTestingData ()
	{
		computeErrorOnGenericData( Params.testing_desired_outputs, ta2, Params.testing_trials_per_epoch,
					   tst_E, tst_pcntCorrect, Params.success_threshold);
	}

	void computeErrorOnGenericData (double[][]   p_desired,
					double[][]  p_observed,
					int           p_trials,
					double[]       p_error,
					double[] p_pcntCorrect, // percent correct
					double  p_successThres)
	{
		double      ssError = 0.0;
		double successCount = 0.0;
		for (int t = 0; t < p_trials; t++) { // E_u: wts do have noise
			for (int o= 0; o < Params.num_output_units; o++) {
				double desiredMinusObserved = p_desired[o][t] - p_observed[o][t];
				ssError += desiredMinusObserved * desiredMinusObserved;
				if (Math.abs(desiredMinusObserved) < p_successThres) successCount += 1;
			}
		}
		double total_responses = (double)(Params.num_output_units * p_trials);
		p_error[0]       =      ssError / total_responses;
		p_pcntCorrect[0] = successCount / total_responses;
	}

	//================================================================================= end compute error
	void adjustFirstLayerWts (){
		for (int h = 0; h < Params.num_hidden_units; h++) {
			double delta_bw = 0.0;
			for (int t = 0; t < Params.training_trials_per_epoch; t++) {
				delta_bw += hid_unit_delta[h][t];
			}
			bw1[h] += a_param * delta_bw;
		} // <===== BPR
		for (int h = 0; h < Params.num_hidden_units; h++){
			for (int i = 0; i < Params.num_input_units; i++) {
				double delta_w = 0.0;
				for (int t = 0; t < Params.training_trials_per_epoch; t++){
					if (Params.enable_momentum && t > 0){delta_w += Params.training_inputs[i][t] * hid_unit_delta[h][t] + Params.momentum_value*(Params.training_inputs[i][t-1] * hid_unit_delta[h][t-1]);}
					else
					delta_w += Params.training_inputs[i][t] * hid_unit_delta[h][t];
				}
				w1[h][i] += a_param * delta_w;
			}
		}
	} // <===== BPR

	void adjustSecondLayerWts () {
		for (int o = 0; o < Params.num_output_units; o++) {
			double delta_bw = 0.0;
			for (int t = 0; t < Params.training_trials_per_epoch; t++) {
				delta_bw += out_unit_delta[o][t];
			}
			bw2[o] += a_param * delta_bw;
		} // <====== BPR
		for (int o = 0; o < Params.num_output_units; o++){
			for (int h = 0; h < Params.num_hidden_units; h++) {
				double delta_w  = 0.0;
				for (int t = 0; t < Params.training_trials_per_epoch; t++) {
					if (Params.enable_momentum && t > 0){delta_w += a1[h][t] * out_unit_delta[o][t] + Params.momentum_value*(a1[h][t-1] * out_unit_delta[o][t-1]);}
					else
					delta_w += a1[h][t] * out_unit_delta[o][t];
				}
				w2[o][h] += a_param * delta_w;
			}
		}
	} // <===== BPR

	void computeOutputDeltas() {
		for (int o = 0; o < Params.num_output_units; o++)
			for (int t = 0; t < Params.training_trials_per_epoch; t++){
				out_unit_delta[o][t] = 4.0 * a2[o][t] * (1.0 - a2[o][t]) * d_minus_a[o][t];
			}
	}

	void computeHiddenDeltas() {
		for (int h = 0; h < Params.num_hidden_units; h++){
			for (int t = 0; t < Params.training_trials_per_epoch; t++){
				hid_unit_delta[h][t] = 0.0;
				for (int o = 0; o < Params.num_output_units; o++)
					hid_unit_delta[h][t] += w2[o][h] * out_unit_delta[o][t];				
				hid_unit_delta[h][t] = 4.0 * a1[h][t] * (1.0 - a1[h][t]) * hid_unit_delta[h][t];
			}
		}
	}

	//==== allocate weight and bias arrays
	void allocateWeightAndBiasArrays() {
		a1   = new double[Params.num_hidden_units][Params.training_trials_per_epoch];
		a2   = new double[Params.num_output_units][Params.training_trials_per_epoch];
		ta1  = new double[Params.num_hidden_units][Params.testing_trials_per_epoch];
		ta2  = new double[Params.num_output_units][Params.testing_trials_per_epoch];
		w1   = new double[Params.num_hidden_units][Params.num_input_units];
		w2   = new double[Params.num_output_units][Params.num_hidden_units];
		bw1  = new double[Params.num_hidden_units];
		bw2  = new double[Params.num_output_units];
	}

	//	------------------------- management of finish arrays --------------------------
	void initFinishArrays ()
	{
		init1DArray (Params.reached_finish_criterion);
		init1DArray (Params.finish_epochs);
	}

	void init1DArray (int[] arrayName)
	{
		for (int n = 0; n < arrayName.length; n++)
			arrayName[n] = 0;
	}

	void writeFinishArray (BufferedWriter writer, int[] arrayName, String varName) throws IOException
	{
		writer.write("\n\n" + varName + " = [\n");
		for (int i = 0; i < arrayName.length; i++)
			writer.write(" "+arrayName[i]);
		writer.write("\n]; % end " + varName);
	}
	//	--------------------------------------------------------------------------------

	BufferedWriter new_writer_in_dir_with_filename (File directory, String filename) throws IOException
	{
		BufferedWriter writer = new BufferedWriter (new FileWriter (new File(directory, filename)));
		return writer;
	}

	static final double sigmoid4 (double x)
	{
		return 1/(1 + Math.exp(-Params.sigmoid_steepness_value * x));
	}

	static final void do_generic_FF_sweep (double[][] p_input, int p_trials,
					       double[][] p_a1, double[] p_bw1, double[][] p_w1,
					       double[][] p_a2, double[] p_bw2, double[][] p_w2)
	{
		for (int t = 0; t < p_trials; t++){
			for (int h = 0; h < Params.num_hidden_units; h++){
				double net_layer_1 = p_bw1[h];
				for (int i = 0; i <  Params.num_input_units; i++) net_layer_1 += p_w1[h][i] * p_input[i][t];
				p_a1[h][t]= sigmoid4(net_layer_1);
			}
			for (int o = 0; o < Params.num_output_units; o++){
				double net_layer_2 = p_bw2[o];
				for (int h = 0; h < Params.num_hidden_units; h++) net_layer_2 += p_w2[o][h] * p_a1[h][t];
				p_a2[o][t] = sigmoid4(net_layer_2);
			}
		}
	}


}

