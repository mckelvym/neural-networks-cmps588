# Neural Networks (CMPS 588) Class Projects

## About

Class projects and files for Neural Networks (CMPS 588) in the Fall of 2008.

## Context

The class project was to use the Psearch program by Dr. Anthony Maida to study the backpropagation algorithm. Psearch trains a two-layer feed-forward network. It searches over the learning rate parameter ("A") and writes the results as MATLAB files. MATLAB scripts then plot the results.

For this project, I added a GUI, command-line options, and a momentum term to Psearch. Then I used it on the XOR problem and on the MONK's problem. The project ends with a paper in the format of a conference paper.

| Folder or file | Contents |
|---|---|
| [Psearch program](#psearch-program) (files at the root) | Java source, MATLAB plot scripts, and the XOR and MONK's data |
| [images_1](images_1) | Figures for the paper |
| [images_2](images_2) | MONK's problem runs: plots, GUI screenshots, and the [parameters of each run](images_2/image_descriptions.txt) |
| [writeup_material](writeup_material) | Project goals, notes, and the final paper |
| [writeup_material](writeup_material) (handouts) | Project handouts from Dr. Maida (see [Credits](#credits)) |
| [gnu/getopt](gnu/getopt) | GNU getopt for Java (see [Credits](#credits)) |

## Build

The [build.sh](build.sh) script compiles the program into `build/` (tested with JDK 17):

```sh
./build.sh
java -cp build Driver        # GUI
java -cp build Driver -v     # command line
```

Run the program from this folder. Psearch copies the plot scripts from the current folder into the results.

## [Psearch program](.)

Dr. Maida's program is in [BPengine.java](BPengine.java) (the backpropagation engine), [Psearch.java](Psearch.java) (the search over the learning rate), [Params.java](Params.java), and the plot scripts [plot_1DPsearch.m](plot_1DPsearch.m), [plot_MSEmeansEbars.m](plot_MSEmeansEbars.m) and [plot_MSEindividualRuns.m](plot_MSEindividualRuns.m).

My additions:

- [PsearchInterface.java](PsearchInterface.java): a GUI to set the data files and the parameters, and to start a search. A progress bar shows the progress of the search. The [screenshot](images_1/psearch_interface.png) shows the GUI.
- [About.java](About.java): the About > SystemInfo dialog. It shows the program version and the Java and system properties.
- [GuiUtils.java](GuiUtils.java): layout helpers for the GUI.
- [Driver.java](Driver.java): the main class. It reads command-line options with GNU getopt. The `-v` option runs the search without the GUI.
- A momentum term in [BPengine.java](BPengine.java) (`-m` option, or "Use Momentum" in the GUI).

Options (the defaults are in brackets):

```
	[-1 file]	 Training input file [2parOddInputs.txt].
	[-2 file]	 Training output file [2parOddOutputs.txt].
	[-3 file]	 Testing input file [2parOddInputs.txt].
	[-4 file]	 Testing output file [2parOddOutputs.txt].
	[-b #]		 BP start value for 'A' [0.12].
	[-e #]		 Max number of epochs [400].
	[-E #]		 Number of epochs per recording (frequency of recording) [1].
	[-i #]		 BP increment value for 'A' [0.02].
	[-h #]		 Number of hidden units [4].
	[-m #]		 Use a momentum value when updating weights.
	[-n #]		 BP number of sets for 'A' [10].
	[-r #]		 Runs per set [20].
	[-s #]		 Success threshold [0.1].
	[-S #]		 Logistic sigmoid activation function steepness value [4.0].
	[-v]		 Disable GUI, run in command line mode.
	[-w #]		 Weights range (will be +/- this number) [0.2].
```

The data files have one trial on each line, with the values separated by commas:

- [2parOddInputs.txt](2parOddInputs.txt) and [2parOddOutputs.txt](2parOddOutputs.txt): the XOR problem (2-bit parity).
- [monk1in.txt](monk1in.txt) and [monk1out.txt](monk1out.txt): the training set of the first MONK's problem (124 trials, 17 inputs).
- [test_monk1in.txt](test_monk1in.txt) and [test_monk1out.txt](test_monk1out.txt): its testing set (432 trials).

The program writes its results into `currentRunBP/`: the initial weights of each run in `initialWtsBiases/`, and the MSE and finishing epochs as MATLAB files in `simulationData/`, together with the plot scripts. Run the plot scripts in MATLAB from `simulationData/`.

A search with the defaults on the XOR problem (`java -cp build Driver -v`) gave these results. Each set has 20 runs. A run that does not finish counts as 400 epochs.

| A | 0.12 | 0.14 | 0.16 | 0.18 | 0.20 | 0.22 | 0.24 | 0.26 | 0.28 | 0.30 |
|---|---|---|---|---|---|---|---|---|---|---|
| Runs that finished | 15 | 15 | 18 | 18 | 18 | 20 | 20 | 20 | 20 | 20 |
| Mean finishing epoch | 351.4 | 312.9 | 278.6 | 248.7 | 223.1 | 201.8 | 186.2 | 171.1 | 156.9 | 147.8 |

The program uses a fixed seed for the initial weights, so these results are the same each time.

Known limitations:

- The weight changes use the derivative of the sigmoid with steepness 4.0 (`4.0 * a * (1.0 - a)` in `computeOutputDeltas` and the hidden unit deltas). The activation function uses the steepness value from `-S`. Thus, for steepness values other than 4.0, the weight changes do not agree with the activation function.
- The weights change once each epoch. The momentum term adds the momentum value times the term of the previous trial in the same epoch, not the weight change of the previous epoch. The biases do not get a momentum term.
- If the plot scripts are not in the current folder, the program prints `IO error in copyFileToDirectory()` and continues without them.
- The program writes all initial weights to the console.

### [Final paper](writeup_material/writeup.odt)

"Analysis of the Backpropagation Algorithm using Psearch" ([PDF](writeup_material/writeup.pdf), [ODT](writeup_material/writeup.odt)) describes the changes to Psearch and the results of these tests on the XOR problem:

- Learning rate: from 0.12 to 0.7, the mean finishing epoch decreases to about 120 epochs at a rate of about 0.45. At higher rates, the learning time and the differences between runs increase.
- Sigmoid steepness: at 1.0 the network does not learn in 400 epochs. Higher values make the network learn faster, but at 20.0 learning becomes unstable.
- Momentum: with a momentum value of 0.5, the network learns faster than with 0.9.
- Hidden units: 3 and 10 hidden units. With 10 hidden units, the network learns faster and with less difference between runs.

On the MONK's problem, no run finished in 400 epochs with the default values. With 1,400 epochs, a learning rate of 0.02, a sigmoid steepness of 3.0, 3 hidden units, and momentum, 10 of 20 runs finished. A run of the program with these values gives the same result:

```sh
java -cp build Driver -v -1 monk1in.txt -2 monk1out.txt -3 test_monk1in.txt -4 test_monk1out.txt \
    -b 0.02 -i 0.02 -n 3 -h 3 -m 0.9 -S 3.0 -e 1400
```

| A | 0.02 | 0.04 | 0.06 |
|---|---|---|---|
| Runs that finished (of 20) | 10 | 1 | 0 |

The paper also says that the best values of all parameters together do not give better results. In some tests, the mean finishing epoch became unstable.

The figures of the paper are in [images_1](images_1). The MONK's problem runs are in [images_2](images_2): for each run, a [screenshot of the parameters](images_2/monks_01_ss.png), the [mean finishing epoch for each A](images_2/monks_01_1dpsearch.png), the [mean MSE](images_2/monks_01_means.png), and the [MSE of each run](images_2/monks_01_indiv.png). [image_descriptions.txt](images_2/image_descriptions.txt) lists the parameters of the first runs.

### Project goals and notes

- [Project goals summary](writeup_material/writeup_2008_10_19.odt) ([PDF](writeup_material/writeup_2008_10_19.pdf), [ODT](writeup_material/writeup_2008_10_19.odt)): the goals for the project. They are to clean up and refactor the code, to add a graphical interface, and to learn how the learning algorithms work.
- [Notes on the project requirements](writeup_material/writeup_some_requirements.pdf): the tests to do (learning rate, sigmoid steepness, momentum, the MONK's problem, and hidden units) and the format of the paper.
- [Notes on the papers](writeup_material/writeup_paper_notes.odt) ([PDF](writeup_material/writeup_paper_notes.pdf), [ODT](writeup_material/writeup_paper_notes.odt)): notes and quotations from the papers in [References](#references).

The PDF files of the ODT documents are later exports.

## Credits

- Dr. Anthony Maida wrote the Psearch program ("Param Search Engine 18Sept04"): [BPengine.java](BPengine.java), [Psearch.java](Psearch.java), [Params.java](Params.java), and the three plot scripts. My changes to it are listed in [Psearch program](#psearch-program).
- Handouts from Dr. Maida in [writeup_material](writeup_material):
  - [pSearchProj_writeup.pdf](writeup_material/pSearchProj_writeup.pdf): "Refactoring and Benchmarking Project", the Psearch project for CMPS 450G in the Fall of 2004.
  - [hierarchPsearch_docs.pdf](writeup_material/hierarchPsearch_docs.pdf): "Hierarchical-Psearch Documentation: Revised" (2004).
  - [perturbPaperTRversion.pdf](writeup_material/perturbPaperTRversion.pdf): B. A. Rowland, A. S. Maida, and I. S. N. Berkeley, "Synaptic Noise as a Means of Implementing Weight-Perturbation Learning (Long Version)", CACS Technical Report TR-2005-2-1.
- [gnu/getopt](gnu/getopt): GNU getopt for Java, Java port by Aaron M. Renn, under the GNU Library General Public License ([COPYING.LIB](gnu/getopt/COPYING.LIB)).
- The MONK's problem data, and the figures [monks_train.jpg](images_1/monks_train.jpg) and [monks_test.jpg](images_1/monks_test.jpg), are from S. B. Thrun et al., "The MONK's Problems: A Performance Comparison of Different Learning Algorithms", Carnegie Mellon University, 1991.

## References

Papers for the literature review of the paper:

1. R. Forsyth, "Neural learning algorithms: some empirical trials," IEE Colloquium on Machine Learning, pp. 8/1–8/7, June 1990.
2. K. L. Jones, I. J. Lustig, and A. L. Kornhauser, "Optimization techniques applied to neural networks: Line search implementation for back propagation," 1990 IJCNN International Joint Conference on Neural Networks, vol. 3, pp. 933–939, June 1990.
3. D. Sarkar, "Methods to speed up error back-propagation learning algorithm," ACM Computing Surveys, vol. 27, no. 4, pp. 519–544, December 1995. [doi:10.1145/234782.234785](https://doi.org/10.1145/234782.234785)
4. M. Ibnkahla, "On the influence of the number of layers on the performance and convergence behavior of the back propagation algorithm," ICASSP-97, vol. 4, pp. 3209–3212, April 1997.
5. W. A. M. Ahmed, E. S. M. Saad, and E. S. A. Aziz, "Modified back propagation algorithm for learning artificial neural networks," Proceedings of the Eighteenth National Radio Science Conference (NRSC 2001), vol. 1, pp. 345–352, 2001.
