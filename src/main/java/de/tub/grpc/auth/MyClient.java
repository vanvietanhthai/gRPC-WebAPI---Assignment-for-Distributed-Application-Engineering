package de.tub.grpc.auth;

import de.tub.MyProto.*;
import de.tub.MyServiceGrpc;
import de.tub.MyServiceGrpc.*;
import io.grpc.*;

import java.nio.channels.Channel;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class MyClient {
    public static void main(String[] args) throws InterruptedException {
        Scanner scanner = new Scanner(System.in);

        ChannelCredentials credentials = InsecureChannelCredentials.create();

        ManagedChannel channel = Grpc.newChannelBuilder("localhost:9008",credentials).build();

        MyServiceBlockingStub stub = MyServiceGrpc.newBlockingStub(channel);

        System.out.println("Enter the necessary information to get the tasks");
        System.out.println("Your TU Berlin Email: ");
        String email = scanner.nextLine();
        System.out.println("Your registration number: ");
        String matrikelNr = scanner.nextLine();


        AskForTaskRequest askForTaskRequest = AskForTaskRequest.newBuilder()
                .setEmail(email)
                .setMatrikelNr(matrikelNr)
                .build();

        AskForTaskResponse askForTaskResponse = stub.createMathTask(askForTaskRequest);

        System.out.println("\n");

        System.out.println("Your receives the following tasks: \n"+ askForTaskResponse );

        System.out.println("\n");

        List<Task> TaskOfUser = new ArrayList<>();

        int count = 0;

        while (true){
            if(count==0) System.out.println("Is there any easy task you want to solve by yourself ? (yes or no)");
            else System.out.println("Another task ? (yes or no)");
            String s1 = scanner.nextLine().trim().toLowerCase();
            if(s1.equals("yes")){
                count++;
                System.out.println("Please enter the Id of the Task");
                int s2 = scanner.nextInt();
                scanner.nextLine();
                boolean found = false;
                for (Task i : askForTaskResponse.getSubTasksList()) {
                    if (s2 == i.getSubTaskId()) {
                        if(!TaskOfUser.contains(i)) {
                            TaskOfUser.add(i);
                            found = true;
                            break;
                        }else {
                            found = true;
                            System.out.println("This Task is already chosen");
                        }
                    }
                }
                if (!found) {
                    System.out.println("This ID does not exist.");
                }
            } else if (s1.equals("no")) {
                break;
            }else System.out.println("Only Yes or No please !!!");
        }

        List<Task> unDoTask = new ArrayList<>();

        for (Task i: askForTaskResponse.getSubTasksList()){
            if(TaskOfUser.contains(i))continue;
            unDoTask.add(i);
        }

        SolutionRequest.Builder sR = SolutionRequest.newBuilder();

        if(!TaskOfUser.isEmpty()){
            for (Task i : TaskOfUser){
                System.out.println(i);
                System.out.println("Please enter your answer of the task");
                int solution = scanner.nextInt();
                Solution solution1 = Solution.newBuilder().setSubTaskId(i.getSubTaskId()).setSolution(solution).build();
                sR.addSolutions(solution1);
            }
        }

        if(!TaskOfUser.isEmpty()) sR.setCheck(0);
        else sR.setCheck(1);

        sR.addAllUnDoTask(unDoTask);
        SolutionRequest solutionRequest = sR.build();


            SolutionResponse solutionResponse = stub.solveMathTask(solutionRequest);

            if(solutionResponse.getSuccessMessage().contains("Your answer is incorrect")){
                System.out.println(solutionResponse.getSuccessMessage());
                List <Task> correctTask = askForTaskResponse.getSubTasksList();
                SolutionRequest solutionRequest1 = SolutionRequest.newBuilder()
                        .setCheck(2)
                        .addAllUnDoTask(correctTask)
                        .build();
                SolutionResponse solutionResponse1 = stub.solveMathTask(solutionRequest1);
                System.out.println(solutionResponse1.getSuccessMessage());
                for(Solution s:solutionResponse1.getAutoSolutionList()){
                    System.out.println("ID: "+s.getSubTaskId()+"- solution: "+s.getSolution());
                }
            }else {
                System.out.println(solutionResponse.getSuccessMessage());
                System.out.println("\nThere are the solutions of the tasks, which are automatically solved\n");
                for(Solution s:solutionResponse.getAutoSolutionList()){
                    System.out.println("ID: "+s.getSubTaskId()+"- solution: "+s.getSolution());
                }
            }


        System.out.println("Have a nice day :))");


        channel.shutdown();
        channel.awaitTermination(30, TimeUnit.SECONDS);
    }

}

