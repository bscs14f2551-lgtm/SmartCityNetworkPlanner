import java.io.*;
import java.util.*;

public class CityGraph {
    static final double INF = 1e9;
    private ArrayList<LocationNode> locations;
    private ArrayList<ArrayList<Edge>> adjList;
    private double[][] adjMatrix;
    private ArrayList<Edge> allRoads;
    private CustomHashTable hashTable;
    private int capacity = 50; // dynamic max slots

    public CityGraph() {
        locations = new ArrayList<>();
        adjList = new ArrayList<>();
        allRoads = new ArrayList<>();
        adjMatrix = new double[capacity][capacity];
        hashTable = new CustomHashTable(19); // prime bucket size
        for (int i = 0; i < capacity; i++) {
            Arrays.fill(adjMatrix[i], INF);
            adjMatrix[i][i] = 0;
        }
    }

    public boolean loadFromFile(String filePath) {
        String[] candidates = {
            filePath,
            "data/city.txt",
            "../data/city.txt",
            "src/data/city.txt",
            "city.txt"
        };

        File targetFile = null;
        for (String candidate : candidates) {
            if (candidate == null) continue;
            File f = new File(candidate);
            if (f.exists() && f.isFile()) {
                targetFile = f;
                break;
            }
        }

        if (targetFile == null) {
            System.out.println("Error: Could not find city.txt. Checked:");
            for (String candidate : candidates) {
                if (candidate != null) {
                    System.out.println("  - " + new File(candidate).getAbsolutePath());
                }
            }
            return false;
        }

        try (Scanner sc = new Scanner(targetFile)) {
            int numLoc = sc.nextInt();
            int numRoads = sc.nextInt();

            for (int i = 0; i < numLoc; i++) {
                if (!sc.hasNext()) {
                    System.out.println("Warning: city.txt ended early while reading locations.");
                    break;
                }
                String name = sc.next();
                char type = sc.next().charAt(0);
                addLocation(name, type, false);
            }

            for (int i = 0; i < numRoads; i++) {
                if (!sc.hasNext()) {
                    System.out.println("Warning: city.txt ended early after " + i + " of " + numRoads + " roads.");
                    break;
                }
                String fromName = sc.next();
                String toName = sc.next();
                double dist = sc.nextDouble();
                int u = hashTable.get(fromName);
                int v = hashTable.get(toName);
                if (u != -1 && v != -1) {
                    addRoad(u, v, dist, false);
                }
            }

            System.out.println("Loaded city data from: " + targetFile.getAbsolutePath());
            return true;
        } catch (FileNotFoundException e) {
            System.out.println("Error: Could not find file at " + targetFile.getAbsolutePath());
            return false;
        }
    }

    // ==================== MODULE 1: LOCATION DIRECTORY ====================
    public boolean addLocation(String name, char type, boolean verbose) {
        if (hashTable.get(name) != -1) {
            if (verbose) System.out.println("Location '" + name + "' already exists.");
            return false;
        }
        int idx = locations.size();
        if (idx >= capacity) expandMatrix();

        LocationNode node = new LocationNode(name, type, idx);
        locations.add(node);
        adjList.add(new ArrayList<>());
        hashTable.put(name, idx);
        if (verbose) System.out.println("Added location: " + name + " (" + node.getTypeLabel() + ")");
        return true;
    }

    private void expandMatrix() {
        int newCap = capacity * 2;
        double[][] newMat = new double[newCap][newCap];
        for (int i = 0; i < newCap; i++) {
            Arrays.fill(newMat[i], INF);
            newMat[i][i] = 0;
        }
        for (int i = 0; i < capacity; i++) {
            System.arraycopy(adjMatrix[i], 0, newMat[i], 0, capacity);
        }
        adjMatrix = newMat;
        capacity = newCap;
    }

    public boolean deleteLocation(String name) {
        int idx = hashTable.get(name);
        if (idx == -1) {
            System.out.println("Location not found.");
            return false;
        }
        locations.get(idx).active = false;
        hashTable.remove(name);

        // Remove incident roads
        adjList.get(idx).clear();
        for (int i = 0; i < locations.size(); i++) {
            adjMatrix[idx][i] = INF;
            adjMatrix[i][idx] = INF;
            adjList.get(i).removeIf(e -> e.to == idx);
        }
        allRoads.removeIf(e -> e.from == idx || e.to == idx);
        System.out.println("Deleted location: " + name);
        return true;
    }

    public void searchLocation(String name) {
        int idx = hashTable.get(name);
        if (idx == -1) {
            System.out.println("Location '" + name + "' not found.");
            return;
        }
        LocationNode node = locations.get(idx);
        System.out.println("\nLocation Found!");
        System.out.println("Name  : " + node.name);
        System.out.println("Type  : " + node.getTypeLabel());
        System.out.println("Index : " + node.index);
        System.out.println("Connected Roads:");
        ArrayList<Edge> edges = adjList.get(idx);
        if (edges.isEmpty()) {
            System.out.println("  (none)");
        } else {
            for (Edge e : edges) {
                String status = e.isClosed ? " [CLOSED]" : "";
                System.out.printf("  -> %-18s (%.1f km)%s\n", locations.get(e.to).name, e.weight, status);
            }
        }
    }

    public void displayHashTable() {
        hashTable.displayTable();
    }

    // ==================== MODULE 2: CITY MAP ====================
    public boolean addRoad(int u, int v, double dist, boolean verbose) {
        if (u == v || !isValidActive(u) || !isValidActive(v)) return false;
        if (adjMatrix[u][v] != INF) {
            if (verbose) System.out.println("Road already exists between these locations.");
            return false;
        }
        adjList.get(u).add(new Edge(u, v, dist));
        adjList.get(v).add(new Edge(v, u, dist));
        adjMatrix[u][v] = dist;
        adjMatrix[v][u] = dist;
        allRoads.add(new Edge(u, v, dist));
        if (verbose) System.out.println("Road added successfully.");
        return true;
    }

    public boolean removeRoad(String fromName, String toName) {
        int u = hashTable.get(fromName);
        int v = hashTable.get(toName);
        if (u == -1 || v == -1 || adjMatrix[u][v] == INF) {
            System.out.println("Road not found.");
            return false;
        }
        adjList.get(u).removeIf(e -> e.to == v);
        adjList.get(v).removeIf(e -> e.to == u);
        adjMatrix[u][v] = INF;
        adjMatrix[v][u] = INF;
        allRoads.removeIf(e -> (e.from == u && e.to == v) || (e.from == v && e.to == u));
        System.out.println("Road removed between " + fromName + " and " + toName + ".");
        return true;
    }

    public void displayAdjacencyList() {
        System.out.println("\n--- Adjacency List ---");
        for (int i = 0; i < locations.size(); i++) {
            if (!locations.get(i).active) continue;
            System.out.printf("%-16s -> ", locations.get(i).name);
            for (Edge e : adjList.get(i)) {
                System.out.printf("[%s, %.1f km] ", locations.get(e.to).name, e.weight);
            }
            System.out.println();
        }
    }

    public void displayAdjacencyMatrix() {
        System.out.println("\n--- Adjacency Matrix (km) ---");
        System.out.printf("%-16s", "");
        for (int i = 0; i < locations.size(); i++) {
            if (!locations.get(i).active) continue;
            System.out.printf("%-8s", shortName(locations.get(i).name));
        }
        System.out.println();

        for (int i = 0; i < locations.size(); i++) {
            if (!locations.get(i).active) continue;
            System.out.printf("%-16s", locations.get(i).name);
            for (int j = 0; j < locations.size(); j++) {
                if (!locations.get(j).active) continue;
                if (adjMatrix[i][j] == INF) System.out.printf("%-8s", "INF");
                else System.out.printf("%-8.1f", adjMatrix[i][j]);
            }
            System.out.println();
        }
    }

    public void displayGraphStats() {
        int activeNodes = 0;
        int maxDeg = -1;
        String busiest = "None";

        for (int i = 0; i < locations.size(); i++) {
            if (!locations.get(i).active) continue;
            activeNodes++;
            int deg = adjList.get(i).size();
            if (deg > maxDeg) {
                maxDeg = deg;
                busiest = locations.get(i).name;
            }
        }
        System.out.println("\n--- City Map Statistics ---");
        System.out.println("Total Locations  : " + activeNodes);
        System.out.println("Total Roads      : " + allRoads.size());
        System.out.println("Busiest Junction : " + busiest + " (" + maxDeg + " connected roads)");
    }

    // ==================== MODULE 3: NETWORK CHECK (BFS & DFS) ====================
    public void bfs(String startName) {
        int start = hashTable.get(startName);
        if (start == -1) { System.out.println("Location not found."); return; }

        boolean[] visited = new boolean[locations.size()];
        Queue<Integer> queue = new LinkedList<>();
        visited[start] = true;
        queue.add(start);

        System.out.print("BFS Order: ");
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            System.out.print(locations.get(curr).name + " ");
            for (Edge e : adjList.get(curr)) {
                if (!visited[e.to] && locations.get(e.to).active) {
                    visited[e.to] = true;
                    queue.add(e.to);
                }
            }
        }
        System.out.println();
    }

    public void dfs(String startName) {
        int start = hashTable.get(startName);
        if (start == -1) { System.out.println("Location not found."); return; }

        boolean[] visited = new boolean[locations.size()];
        System.out.print("DFS Order: ");
        dfsHelper(start, visited);
        System.out.println();
    }

    private void dfsHelper(int curr, boolean[] visited) {
        visited[curr] = true;
        System.out.print(locations.get(curr).name + " ");
        for (Edge e : adjList.get(curr)) {
            if (!visited[e.to] && locations.get(e.to).active) {
                dfsHelper(e.to, visited);
            }
        }
    }

    public void checkConnectivity() {
        boolean[] visited = new boolean[locations.size()];
        int components = 0;

        System.out.println("\n--- Connectivity Report ---");
        for (int i = 0; i < locations.size(); i++) {
            if (locations.get(i).active && !visited[i]) {
                components++;
                ArrayList<String> area = new ArrayList<>();
                collectComponent(i, visited, area);
                System.out.println("Area " + components + ": " + String.join(", ", area));
            }
        }
        if (components == 1) {
            System.out.println("Result: The ENTIRE city is connected!");
        } else {
            System.out.println("Result: The city is DISCONNECTED into " + components + " separate areas.");
        }
    }

    private void collectComponent(int u, boolean[] visited, ArrayList<String> area) {
        visited[u] = true;
        area.add(locations.get(u).name);
        for (Edge e : adjList.get(u)) {
            if (!visited[e.to] && locations.get(e.to).active) {
                collectComponent(e.to, visited, area);
            }
        }
    }

    public void fewestRoadsBFS(String startName, String endName) {
        int start = hashTable.get(startName);
        int end = hashTable.get(endName);
        if (start == -1 || end == -1) { System.out.println("Invalid location(s)."); return; }

        boolean[] visited = new boolean[locations.size()];
        int[] parent = new int[locations.size()];
        Arrays.fill(parent, -1);

        Queue<Integer> q = new LinkedList<>();
        visited[start] = true;
        q.add(start);

        while (!q.isEmpty()) {
            int u = q.poll();
            if (u == end) break;
            for (Edge e : adjList.get(u)) {
                if (!visited[e.to] && locations.get(e.to).active) {
                    visited[e.to] = true;
                    parent[e.to] = u;
                    q.add(e.to);
                }
            }
        }

        if (!visited[end]) {
            System.out.println("No route exists between " + startName + " and " + endName + ".");
            return;
        }
        ArrayList<String> path = new ArrayList<>();
        for (int curr = end; curr != -1; curr = parent[curr]) {
            path.add(locations.get(curr).name);
        }
        Collections.reverse(path);
        System.out.println("Fewest roads needed: " + (path.size() - 1));
        System.out.println("Path: " + String.join(" -> ", path));
    }

    // ==================== MODULE 4: FIBRE NETWORK (KRUSKAL & PRIM) ====================
    public void runKruskal() {
        System.out.println("\n--- Kruskal's Algorithm (MST) ---");
        ArrayList<Edge> sortedEdges = new ArrayList<>(allRoads);
        Collections.sort(sortedEdges);

        DisjointSet ds = new DisjointSet(locations.size());
        double totalWeight = 0;
        ArrayList<Edge> mst = new ArrayList<>();

        for (Edge e : sortedEdges) {
            if (!locations.get(e.from).active || !locations.get(e.to).active) continue;
            String uName = locations.get(e.from).name;
            String vName = locations.get(e.to).name;
            if (ds.union(e.from, e.to)) {
                mst.add(e);
                totalWeight += e.weight;
                System.out.printf("ACCEPTED: %-16s -- %-16s (%.1f km) [connects components]\n", uName, vName, e.weight);
            } else {
                System.out.printf("REJECTED: %-16s -- %-16s (%.1f km) [creates a cycle]\n", uName, vName, e.weight);
            }
        }
        System.out.printf("Total Fibre Cable Length (Kruskal): %.2f km\n", totalWeight);
    }

    public void runPrim(String centralOfficeName) {
        int start = hashTable.get(centralOfficeName);
        if (start == -1) { System.out.println("Central office not found."); return; }

        System.out.println("\n--- Prim's Algorithm (MST from " + centralOfficeName + ") ---");
        boolean[] inMST = new boolean[locations.size()];
        MinHeap pq = new MinHeap();
        double totalWeight = 0;

        inMST[start] = true;
        for (Edge e : adjList.get(start)) {
            if (locations.get(e.to).active) pq.insert(e);
        }

        while (!pq.isEmpty()) {
            Edge e = pq.extractMin();
            if (inMST[e.to] || !locations.get(e.to).active) continue;

            inMST[e.to] = true;
            totalWeight += e.weight;
            System.out.printf("ADDED: %-16s -- %-16s (%.1f km)\n",
                    locations.get(e.from).name, locations.get(e.to).name, e.weight);

            for (Edge next : adjList.get(e.to)) {
                if (!inMST[next.to] && locations.get(next.to).active) {
                    pq.insert(next);
                }
            }
        }
        System.out.printf("Total Fibre Cable Length (Prim)   : %.2f km\n", totalWeight);
    }

    // ==================== MODULE 5: EMERGENCY DISPATCH (DIJKSTRA) ====================
    public void emergencyDispatch(String targetName, boolean allowRoadClosure, Scanner sc) {
        int target = hashTable.get(targetName);
        if (target == -1) { System.out.println("Location not found."); return; }

        DispatchResult initial = findNearestHospitalDijkstra(target);
        if (initial == null) {
            System.out.println("No hospital can reach " + targetName + "!");
            return;
        }
        System.out.println("\nNearest Hospital: " + initial.hospitalName);
        System.out.printf("Route: %s : %.1f km\n", initial.route, initial.distance);

        if (allowRoadClosure) {
            System.out.print("\nClose a road to test detour? (y/n): ");
            String ans = sc.next();
            if (ans.equalsIgnoreCase("y")) {
                System.out.print("Enter first location of road to close: ");
                String r1 = sc.next();
                System.out.print("Enter second location of road to close: ");
                String r2 = sc.next();
                if (setRoadClosed(r1, r2, true)) {
                    DispatchResult detour = findNearestHospitalDijkstra(target);
                    if (detour == null) {
                        System.out.println("After closing " + r1 + "-" + r2 + ", " + targetName + " CANNOT be reached by any hospital!");
                    } else {
                        System.out.println("\nNew Nearest Hospital: " + detour.hospitalName);
                        System.out.printf("New Route: %s : %.1f km\n", detour.route, detour.distance);
                        System.out.printf("Extra Distance: +%.1f km\n", (detour.distance - initial.distance));
                    }
                    // Restore road after simulation
                    setRoadClosed(r1, r2, false);
                } else {
                    System.out.println("Road not found.");
                }
            }
        }
    }

    static class DispatchResult {
        String hospitalName, route;
        double distance;
        DispatchResult(String h, String r, double d) {
            this.hospitalName = h; this.route = r; this.distance = d;
        }
    }

    private DispatchResult findNearestHospitalDijkstra(int target) {
        int n = locations.size();
        double[] dist = new double[n];
        int[] parent = new int[n];
        boolean[] visited = new boolean[n];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);

        dist[target] = 0;

        for (int i = 0; i < n; i++) {
            int u = -1;
            double best = INF;
            for (int j = 0; j < n; j++) {
                if (!visited[j] && locations.get(j).active && dist[j] < best) {
                    best = dist[j];
                    u = j;
                }
            }
            if (u == -1) break;
            visited[u] = true;

            for (Edge e : adjList.get(u)) {
                if (e.isClosed || !locations.get(e.to).active) continue;
                if (dist[u] + e.weight < dist[e.to]) {
                    dist[e.to] = dist[u] + e.weight;
                    parent[e.to] = u;
                }
            }
        }

        // Find nearest hospital
        int bestHosp = -1;
        double minDist = INF;
        for (int i = 0; i < n; i++) {
            if (locations.get(i).active && locations.get(i).type == 'H' && dist[i] < minDist) {
                minDist = dist[i];
                bestHosp = i;
            }
        }
        if (bestHosp == -1) return null;

        // Reconstruct path from Hospital -> Target
        ArrayList<String> path = new ArrayList<>();
        for (int curr = bestHosp; curr != -1; curr = parent[curr]) {
            path.add(locations.get(curr).name);
        }
        return new DispatchResult(locations.get(bestHosp).name, String.join(" -> ", path), minDist);
    }

    private boolean setRoadClosed(String n1, String n2, boolean closed) {
        int u = hashTable.get(n1);
        int v = hashTable.get(n2);
        if (u == -1 || v == -1) return false;
        boolean found = false;
        for (Edge e : adjList.get(u)) if (e.to == v) { e.isClosed = closed; found = true; }
        for (Edge e : adjList.get(v)) if (e.to == u) { e.isClosed = closed; found = true; }
        return found;
    }

    // ==================== MODULE 6: FIRE STATION (FLOYD-WARSHALL) ====================
    public void fireStationPlanner(Scanner sc) {
        int n = locations.size();
        double[][] dist = new double[n][n];
        int[][] next = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = adjMatrix[i][j];
                if (adjMatrix[i][j] != INF && i != j) next[i][j] = j;
                else next[i][j] = -1;
            }
        }

        for (int k = 0; k < n; k++) {
            if (!locations.get(k).active) continue;
            for (int i = 0; i < n; i++) {
                if (!locations.get(i).active) continue;
                for (int j = 0; j < n; j++) {
                    if (!locations.get(j).active) continue;
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        // 1. Print All-Pairs Shortest Distance Table
        System.out.println("\n--- Floyd-Warshall All-Pairs Shortest Distances (km) ---");
        System.out.printf("%-16s", "");
        for (int j = 0; j < n; j++) {
            if (!locations.get(j).active) continue;
            System.out.printf("%-8s", shortName(locations.get(j).name));
        }
        System.out.println();

        int bestSite = -1;
        double bestEccentricity = INF;

        for (int i = 0; i < n; i++) {
            if (!locations.get(i).active) continue;
            System.out.printf("%-16s", locations.get(i).name);
            double maxDist = 0;
            for (int j = 0; j < n; j++) {
                if (!locations.get(j).active) continue;
                if (dist[i][j] >= INF) {
                    System.out.printf("%-8s", "INF");
                    maxDist = INF;
                } else {
                    System.out.printf("%-8.1f", dist[i][j]);
                    if (dist[i][j] > maxDist) maxDist = dist[i][j];
                }
            }
            System.out.println();
            if (maxDist < bestEccentricity) {
                bestEccentricity = maxDist;
                bestSite = i;
            }
        }

        // 2. Recommend Best Fire Station Location
        if (bestSite != -1) {
            System.out.printf("\nRecommended Fire Station Location: %s (farthest distance to any location: %.1f km)\n",
                    locations.get(bestSite).name, bestEccentricity);
        }

        // 3. Shortest path between any two locations
        System.out.print("\nView shortest path between two locations? (y/n): ");
        if (sc.next().equalsIgnoreCase("y")) {
            System.out.print("Enter start location: ");
            int u = hashTable.get(sc.next());
            System.out.print("Enter end location: ");
            int v = hashTable.get(sc.next());
            if (u == -1 || v == -1 || next[u][v] == -1) {
                System.out.println("No route found between those locations.");
            } else {
                ArrayList<String> path = new ArrayList<>();
                int curr = u;
                path.add(locations.get(curr).name);
                while (curr != v) {
                    curr = next[curr][v];
                    path.add(locations.get(curr).name);
                }
                System.out.printf("Shortest Path: %s (%.1f km)\n", String.join(" -> ", path), dist[u][v]);
            }
        }
    }

    public int getLocationIndex(String name) {
        return hashTable.get(name);
    }

    private boolean isValidActive(int idx) {
        return idx >= 0 && idx < locations.size() && locations.get(idx).active;
    }

    private String shortName(String name) {
        return name.length() <= 7 ? name : name.substring(0, 7);
    }
}