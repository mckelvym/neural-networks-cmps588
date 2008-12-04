% Sept 18, 2004
% plot_1DPsearch.m
% plots mean finishing epoch as a function of A param
clear;
BPfinishEpoch;
BP_A_params;
%KKfinishEpoch;
%KK_A_params;
mfeTanspose = finishEpochMatrix';
mean_values = mean(mfeTanspose);
figure('Name', ['Finishing Epoch'])
plot(A_param_values, mean_values);
xlabel([algorithm, ': A param value']);
ylabel(['mean finishing epoch: ', num2str(n_of_runs) , ' runs']);
title(['Epochs to finish vs A-param;']);
stdDevFinishEpoch  =  std(mfeTanspose)
mseStdErrFin  = (1/sqrt(n_of_runs)) * stdDevFinishEpoch;
hold on
errorbar(A_param_values, mean_values, mseStdErrFin)
