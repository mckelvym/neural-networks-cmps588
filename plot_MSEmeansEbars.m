% Sept 18, 20004
% filename: plot_MSEmeansEbars.m
% plots means stderror of mse
% creates two plots in a subplot
clear;
BPmseMatrixA0p12B0p0; % change file name here
% causes mseMatrix to be defined
%        finishVec to be defined
if strcmp(typeOfData,'training')
    workingMatrix = mseMatrix;
else
    workingMatrix = mseMatrixTst;
end
mseMeans = mean(workingMatrix);
mseSigma =  std(workingMatrix);
[n_of_runs, number_of_epochs] = size(workingMatrix);
mseStdErr = (1/sqrt(n_of_runs)) * mseSigma;
x = 1:number_of_epochs;
figure('Name', [filename, ': MSE w/ standard error bars'])
subplot(1,3,1)
plot(x, mseMeans);
xlabel('Epoch');
ylabel('MSE');
title([algorithm, ' 2par: ', num2str(n_hid_units), ' hids; ', num2str(n_of_runs), 'rps; \alpha=', num2str(alpha)])
axis([1 number_of_epochs 0 0.45])
hold on
errorbar(x, mseMeans, mseStdErr);
hold off
% starting second plot
mseMatrixFinish = workingMatrix;
finishEpochForFin = finishEpoch;
for i = n_of_runs:-1:1
%    i
    if finishBooleans(i) == 0 
        mseMatrixFinish(i,:) = [];
        finishEpochForFin(i) = [];
    end;
end;
[rowsMSE_FIN, cols] = size(mseMatrixFinish);
mseMeansFin = mean(mseMatrixFinish);
mseSigmaFin   =  std(mseMatrixFinish);
mseStdErrFin  = (1/sqrt(n_of_runs)) * mseSigmaFin;
subplot(1,3,2)
plot(x, mseMeansFin);
xlabel('Epoch');
ylabel('MSE');
title(['2par: ', num2str(rowsMSE_FIN), '/', num2str(n_of_runs), ' finishing runs'])
axis([1 number_of_epochs 0 0.45])
hold on
errorbar(x, mseMeansFin, mseStdErrFin);
hold off
% starting third plot
subplot(1,3,3)
meanFinishEpoch = mean(finishEpochForFin)
stdDevFinishEpoch  =  std(finishEpochForFin)
meanFinishStdErr = stdDevFinishEpoch/sqrt(rowsMSE_FIN)
hist(finishEpochForFin)
xlabel('Epoch');
ylabel('Number of successes');
title(['Epoch finished: \mu=', num2str(round(meanFinishEpoch)), '; \sigmaErr=', num2str(round(meanFinishStdErr))])
