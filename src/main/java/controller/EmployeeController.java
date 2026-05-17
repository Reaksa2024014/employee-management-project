package controller;

import dto.EmployeeCreateRequest;
import dto.EmployeeResponse;
import exceptions.EmployeeException;
import service.EmployeeService;
import view.EmployeeView;

import java.util.List;

public class EmployeeController {

    private final EmployeeView view;
    private final EmployeeService service;

    public EmployeeController(EmployeeView view, EmployeeService service){
        this.view = view;
        this.service = service;
    }

    public void create(){
        EmployeeCreateRequest request = view.createEmployee();
        EmployeeResponse response = service.createEmployee(request);
        view.displayEmployeeResponse(response, "Created Employee");

    }

    public void update(){
        long id = view.inputId();
        try {
            EmployeeResponse existing = service.getEmployeeById(id);
            view.displayEmployeeResponse(existing, "Employee to Update");

            EmployeeCreateRequest request = view.createEmployee();
            EmployeeResponse updated = service.updateEmployee(id, request);
            view.displayEmployeeResponse(updated, "Updated Employee");

        } catch (EmployeeException e) {
            System.out.println("Info: " + e.getMessage());
        }
    }


    public void getAll(){
        List<EmployeeResponse> responseList = service.getAllEmployees();
        view.displayTableEmployee(responseList);
    }

    public void getById(){
        long id = view.inputId();
        EmployeeResponse response = service.getEmployeeById(id);
        view.displayEmployeeResponse(response, "Employee Details");
    }

    public void delete(){
        long id = view.inputId();
        try {
            EmployeeResponse existing = service.getEmployeeById(id);
            view.displayEmployeeResponse(existing, "Employee to Delete");

            System.out.print("Are you sure you want to delete this employee? (yes/no): ");

            boolean confirmed = view.confirm();
            if (confirmed) {
                service.deleteEmployee(id);
                System.out.println("Employee deleted successfully.");
            } else {
                System.out.println("Delete cancelled.");
            }

        } catch (EmployeeException e) {
            System.out.println("Info: " + e.getMessage());
        }
    }


    public void start(){
        while (true){
            int option = view.showMenuAndGetOption();
            if (option == 0){
                System.out.println("!! Exiting...");
                System.exit(0);
            }
            switch (option){
                case 1 -> create();
                case 2 -> update();
                case 3 -> getAll();
                case 4 -> {
                    try {
                        getById();
                    } catch (EmployeeException e) {
                        System.out.println("Info: " + e.getMessage());
                    }
                }
                case 5 -> delete();
                default -> System.out.println("Invalid Option.");
            }
        }
    }

}
