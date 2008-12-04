% Filename: plot_MSEindividualRuns.m
% Sept 18, 2004
% Each row of BPmseMatrix holds a simulation run
% This program plots up to 200 individual simulation runs
clear;
BPmseMatrixA0p12B0p0; %  change file name
%CWmseMatrixA2p1B0p20;
%KKmseMatrixA0p5B0p20
% causes mseMatrix to be defined
%        finishVec to be defined
if strcmp(typeOfData,'training')
    workingMatrix = mseMatrix;
else
    workingMatrix = mseMatrixTst;
end
mseMeans = mean(workingMatrix);
mseStd   =  std(workingMatrix);
[number_of_runs, number_of_epochs] = size(workingMatrix);
x = 1:number_of_epochs;
if number_of_runs <= 100
    figure('Name', [filename, ': MSE for individual runs'])
    for i=1:number_of_runs
        if number_of_runs <= 20
            subplot(2,10,i);
        elseif number_of_runs <= 60
            subplot(3,20,i);
        else 
            subplot(5,20,i);
        end
        plot(x, workingMatrix(i,:));
        title(['N', num2str(i)]);
        axis([1 number_of_epochs 0 0.30]);
    end
else % just plot the first 200 runs in batches of 100
    figure('Name', [filename, ': MSE for individual runs'])
    for i=1:100
        i
        subplot(5,20,i);
        plot(x, workingMatrix(i,:));
        title(['N', num2str(i)]);
        axis([1 number_of_epochs 0 0.30]);
    end
    clear; % plot the 2nd batch
    BPmseMatrixA0p0B0p12;
    mseMeans = mean(workingMatrix);
    mseStd   =  std(workingMatrix);
    [number_of_runs, number_of_epochs] = size(workingMatrix);
    x = 1:number_of_epochs;
    figure('Name', [filename, ': MSE for individual runs'])
    for i=101:200
        i
        subplot(5,20,i-100);
        plot(x, workingMatrix(i,:));
        title(['N', num2str(i)]);
        axis([1 number_of_epochs 0 0.30]);
    end
end
