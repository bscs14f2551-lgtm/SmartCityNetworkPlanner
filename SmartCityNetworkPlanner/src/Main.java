import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        CityGraph city = new CityGraph();
        if (!city.loadFromFile("data/city.txt")) {
            System.out.println("Make sure data/city.txt exists in your project root!");
            return;
        }

        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n==========================================");
            System.out.println("      METROPULSE CITY NETWORK PLANNER     ");
            System.out.println("==========================================");
            System.out.println("1. Location Directory (Hashing)");
            System.out.println("2. City Map (Graph Representation)");
            System.out.println("3. Network Check (BFS & DFS)");
            System.out.println("4. Fibre Network Planner (Kruskal & Prim)");
            System.out.println("5. Emergency Dispatch (Dijkstra)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            System.out.print("Select a module: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    locationDirectoryMenu(city, sc);
                    break;
                case 2:
                    cityMapMenu(city, sc);
                    break;
                case 3:
                    networkCheckMenu(city, sc);
                    break;
                case 4:
                    city.runKruskal();
                    System.out.print("\nEnter central office location for Prim's: ");
                    city.runPrim(sc.next());
                    break;
                case 5:
                    System.out.print("Enter emergency location: ");
                    city.emergencyDispatch(sc.next(), true, sc);
                    break;
                case 6:
                    city.fireStationPlanner(sc);
                    break;
                case 0:
                    System.out.println("Exiting MetroPulse City Network Planner. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        } while (choice != 0);

        sc.close();
    }

    private static void locationDirectoryMenu(CityGraph city, Scanner sc) {
        System.out.println("\n--- Module 1: Location Directory ---");
        System.out.println("1. Search Location");
        System.out.println("2. Add Location");
        System.out.println("3. Delete Location");
        System.out.println("4. Display Hash Table & Stats");
        System.out.print("Choice: ");
        int c = sc.nextInt();
        switch (c) {
            case 1:
                System.out.print("Enter location name: ");
                city.searchLocation(sc.next());
                break;
            case 2:
                System.out.print("Enter new location name: ");
                String name = sc.next();
                System.out.print("Enter type (H=Hospital, N=Normal): ");
                char type = sc.next().charAt(0);
                city.addLocation(name, type, true);
                break;
            case 3:
                System.out.print("Enter location name to delete: ");
                city.deleteLocation(sc.next());
                break;
            case 4:
                city.displayHashTable();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void cityMapMenu(CityGraph city, Scanner sc) {
        System.out.println("\n--- Module 2: City Map ---");
        System.out.println("1. Display Adjacency List");
        System.out.println("2. Display Adjacency Matrix");
        System.out.println("3. Add New Road");
        System.out.println("4. Remove Road");
        System.out.println("5. Show Graph Stats & Busiest Junction");
        System.out.print("Choice: ");
        int c = sc.nextInt();
        switch (c) {
            case 1:
                city.displayAdjacencyList();
                break;
            case 2:
                city.displayAdjacencyMatrix();
                break;
            case 3:
                System.out.print("From location: ");
                int u = city.getLocationIndex(sc.next());
                System.out.print("To location: ");
                int v = city.getLocationIndex(sc.next());
                System.out.print("Distance (km): ");
                double d = sc.nextDouble();
                if (u != -1 && v != -1) city.addRoad(u, v, d, true);
                else System.out.println("Invalid location(s).");
                break;
            case 4:
                System.out.print("From location: ");
                String f = sc.next();
                System.out.print("To location: ");
                String t = sc.next();
                city.removeRoad(f, t);
                break;
            case 5:
                city.displayGraphStats();
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void networkCheckMenu(CityGraph city, Scanner sc) {
        System.out.println("\n--- Module 3: Network Check ---");
        System.out.println("1. Print BFS & DFS Order");
        System.out.println("2. Check City Connectivity");
        System.out.println("3. Fewest Roads Between Two Locations");
        System.out.print("Choice: ");
        int c = sc.nextInt();
        switch (c) {
            case 1:
                System.out.print("Enter starting location: ");
                String s = sc.next();
                city.bfs(s);
                city.dfs(s);
                break;
            case 2:
                city.checkConnectivity();
                break;
            case 3:
                System.out.print("Start location: ");
                String a = sc.next();
                System.out.print("End location: ");
                String b = sc.next();
                city.fewestRoadsBFS(a, b);
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }
}