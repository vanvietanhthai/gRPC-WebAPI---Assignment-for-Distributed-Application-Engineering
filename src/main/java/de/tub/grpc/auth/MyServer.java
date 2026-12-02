package de.tub.grpc.auth;
import de.tub.Assignment2Grpc;
import de.tub.Assignment2Grpc.*;
import de.tub.Assignment2OuterClass.*;
import de.tub.MyProto.*;
import de.tub.MyServiceGrpc.*;
import io.grpc.*;
import io.grpc.stub.StreamObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MyServer {
    static  String auth;
    static int taskId;

    public static void main(String[] args) throws Exception {
        ServerCredentials credentials = InsecureServerCredentials.create();

        Server server = Grpc.newServerBuilderForPort(9008,credentials).addService(new MyServerImpl()).build();

        server.start();

        Runtime.getRuntime().addShutdownHook(new Thread(){
            @Override
            public void run() {
                try {
                    server.shutdown().awaitTermination(30, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println("Server is shut down");
            }
        });

        server.awaitTermination();

    }

    public static class MyServerImpl extends MyServiceImplBase {
        static final String target = "34.32.36.165:8080";
        @Override
        public void createMathTask(AskForTaskRequest request, StreamObserver<AskForTaskResponse> responseObserver) {
            auth = AuthEncoder.generateAuthString(request.getEmail(),request.getMatrikelNr());

            ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create()).build();

            Assignment2BlockingStub stub = Assignment2Grpc.newBlockingStub(channel);

            CreateMathTaskRequest createMathTaskRequest = CreateMathTaskRequest.newBuilder().setAuth(auth).build();

            CreateMathTaskResponse createMathTaskResponse = stub.createMathTask(createMathTaskRequest);

            taskId = createMathTaskResponse.getTaskId();

            System.out.println("Server receives ID: " + taskId);

            GetMathTaskRequest getMathTaskRequest = GetMathTaskRequest.newBuilder()
                    .setAuth(auth)
                    .setTaskId(taskId)
                    .build();

            GetMathTaskResponse getTaskResponse = stub.getMathTask(getMathTaskRequest);

            System.out.println("\nServer receives the following tasks"+getTaskResponse);

            List <MathTask> taskList = getTaskResponse.getSubTasksList();

            AskForTaskResponse.Builder taskResponse = AskForTaskResponse.newBuilder();

            for (MathTask t1 : taskList){
                Task task = Task.newBuilder().setSubTaskId(t1.getSubTaskId())
                        .setFirstNumber(t1.getFirstNumber())
                        .setSecondNumber(t1.getSecondNumber())
                        .setOperation(t1.getOperation())
                        .build();
                taskResponse.addSubTasks(task);
            }

            AskForTaskResponse askForTaskResponse = taskResponse.build();
            responseObserver.onNext(askForTaskResponse);

            responseObserver.onCompleted();
        }

        @Override
        public void solveMathTask(SolutionRequest request, StreamObserver<SolutionResponse> responseObserver) {

            ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create()).build();

            Assignment2BlockingStub stub = Assignment2Grpc.newBlockingStub(channel);

            List<Solution> solutionList = request.getSolutionsList();

            List<Task> unDoTaskList = request.getUnDoTaskList();

            SolveMathTaskRequest.Builder solveTaskRequest = SolveMathTaskRequest.newBuilder();

            for (Solution s : solutionList){
                SolvedMathTask answer = SolvedMathTask.newBuilder()
                        .setSubTaskId(s.getSubTaskId())
                        .setSolution(s.getSolution())
                        .build();
                solveTaskRequest.addSolutions(answer).build();
            }

            List<Solution> solutionsForUnDoTask = new ArrayList<>();

            for (Task i : unDoTaskList) {
                String op = i.getOperation();
                int solution = 0;
                switch (op) {
                    case "+": solution = i.getFirstNumber() + i.getSecondNumber();break;
                    case "-": solution = i.getFirstNumber() - i.getSecondNumber();break;
                    case "*": solution = i.getFirstNumber() * i.getSecondNumber();break;
                    case "/": solution = i.getFirstNumber() / i.getSecondNumber();break;
                    case "%": solution = i.getFirstNumber() % i.getSecondNumber();break;
                }

                SolvedMathTask solution1 = SolvedMathTask.newBuilder().setSubTaskId(i.getSubTaskId()).setSolution(solution).build();
                solveTaskRequest.addSolutions(solution1);
                Solution solution2 = Solution.newBuilder().setSubTaskId(i.getSubTaskId()).setSolution(solution).build();
                solutionsForUnDoTask.add(solution2);
            }

            SolveMathTaskRequest solveMathTaskRequest = solveTaskRequest.setAuth(auth)
                    .setTaskId(taskId)
                    .build();

            System.out.println("\nServer receives the feedback from API");

            SolutionResponse.Builder solutionResponse1 = SolutionResponse.newBuilder();

            try {
                SolveMathTaskResponse solveMathTaskResponse = stub.solveMathTask(solveMathTaskRequest);

                System.out.println(solveMathTaskResponse);

                if (request.getCheck()==0) solutionResponse1.setSuccessMessage("Good job, well done");
                if (request.getCheck()==1) solutionResponse1.setSuccessMessage("All of the task will be automatically solved");
                if (request.getCheck()==2) solutionResponse1.setSuccessMessage("This is the results of all the task");

                solutionResponse1.addAllAutoSolution(solutionsForUnDoTask);

            }catch (Exception e){
                e.printStackTrace();
                solutionResponse1.setSuccessMessage("\nYour answer is incorrect")
                                 .addAllAutoSolution(solutionsForUnDoTask);
            }

            SolutionResponse solutionResponse = solutionResponse1.build();
            responseObserver.onNext(solutionResponse);
            responseObserver.onCompleted();
        }
    }


}

