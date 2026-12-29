/******************************************************************************
 *  Compilation:  javac GraphGenerator.java
 *  Execution:    java GraphGenerator V E
 *  Dependencies: Graph.java
 *
 *  A graph generator.
 *
 *  For many more graph generators, see
 *  http://networkx.github.io/documentation/latest/reference/generators.html
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

/**
 *  The {@code GraphGenerator} class provides static methods for creating
 *  various graphs, including Erdos-Renyi random graphs, random bipartite
 *  graphs, random k-regular graphs, and random labeled trees.
 *  <p>
 *  For additional documentation, see <a href="https://algs4.cs.princeton.edu/41graph">Section 4.1</a> of
 *  <i>Algorithms, 4th Edition</i> by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public class GraphGenerator {
    private static final class Edge implements Comparable<Edge> {
        private int v;
        private int w;

        private Edge(int v, int w) {
            if (v < w) {
                this.v = v;
                this.w = w;
            }
            else {
                this.v = w;
                this.w = v;
            }
        }

        public int compareTo(Edge that) {
            if (this.v < that.v) return -1;
            if (this.v > that.v) return +1;
            if (this.w < that.w) return -1;
            if (this.w > that.w) return +1;
            return 0;
        }
    }

    // this class cannot be instantiated
    private GraphGenerator() { }

    /**
     * Returns a random simple graph containing {@code V} vertices and {@code E} edges.
     *
     * @param V the number of vertices
     * @param E the number of edges
     * @return a random simple graph on {@code V} vertices, containing a total
     *     of {@code E} edges
     * @throws IllegalArgumentException if no such simple graph exists
     */
    public static Graph simple(int V, int E) {
        if (E > (long) V*(V-1)/2) throw new IllegalArgumentException("Too many edges");
        if (E < 0)                throw new IllegalArgumentException("Too few edges");
        Graph graph = new Graph(V);
        SET<Edge> set = new SET<Edge>();
        while (graph.E() < E) {
            int v = StdRandom.uniformInt(V);
            int w = StdRandom.uniformInt(V);
            Edge e = new Edge(v, w);
            if ((v != w) && !set.contains(e)) {
                set.add(e);
                graph.addEdge(v, w);
            }
        }
        return graph;
    }

    /**
     * Returns a random simple graph on {@code V} vertices, with an
     * edge between any two vertices with probability {@code p}. This is sometimes
     * referred to as the Erdos-Renyi random graph model.
     *
     * @param V the number of vertices
     * @param p the probability of choosing an edge
     * @return a random simple graph on {@code V} vertices, with an edge between
     *     any two vertices with probability {@code p}
     * @throws IllegalArgumentException if probability is not between 0 and 1
     */
    public static Graph simple(int V, double p) {
        if (!(p >= 0.0 && p <= 1.0)) {
            throw new IllegalArgumentException("Probability must be between 0 and 1");
        }
        Graph graph = new Graph(V);
        for (int v = 0; v < V; v++)
            for (int w = v+1; w < V; w++)
                if (StdRandom.bernoulli(p))
                    graph.addEdge(v, w);
        return graph;
    }

    /**
     * Returns the complete graph on {@code V} vertices.
     *
     * @param V the number of vertices
     * @return the complete graph on {@code V} vertices
     */
    public static Graph complete(int V) {
        return simple(V, 1.0);
    }

    /**
     * Returns a complete bipartite graph on {@code V1} and {@code V2} vertices.
     *
     * @param V1 the number of vertices in one partition
     * @param V2 the number of vertices in the other partition
     * @return a complete bipartite graph on {@code V1} and {@code V2} vertices
     * @throws IllegalArgumentException if the number of edges exceeds {@code Integer.MAX_VALUE}
     * @throws IllegalArgumentException if either partition size is negative
     */
    public static Graph completeBipartite(int V1, int V2) {
        if (V1 < 0 || V2 < 0) throw new IllegalArgumentException("Partition sizes must be nonnegative");
        long edges = (long) V1 * V2;
        if (edges > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Too many edges");
        return bipartite(V1, V2, 1.0);
    }

    /**
     * Returns a random simple bipartite graph on {@code V1} and {@code V2} vertices
     * with {@code E} edges.
     *
     * @param V1 the number of vertices in one partition
     * @param V2 the number of vertices in the other partition
     * @param E the number of edges
     * @return a random simple bipartite graph on {@code V1} and {@code V2} vertices,
     *    containing a total of {@code E} edges
     * @throws IllegalArgumentException if either partition size is negative
     * @throws IllegalArgumentException if no such simple bipartite graph exists
     */
    public static Graph bipartite(int V1, int V2, int E) {
        if (V1 < 0 || V2 < 0) throw new IllegalArgumentException("Partition sizes must be nonnegative");
        if (E > (long) V1*V2) throw new IllegalArgumentException("Too many edges");
        if (E < 0)            throw new IllegalArgumentException("Too few edges");
        Graph graph = new Graph(V1 + V2);

        int[] vertices = new int[V1 + V2];
        for (int i = 0; i < V1 + V2; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);

        SET<Edge> set = new SET<Edge>();
        while (graph.E() < E) {
            int i = StdRandom.uniformInt(V1);
            int j = V1 + StdRandom.uniformInt(V2);
            Edge e = new Edge(vertices[i], vertices[j]);
            if (!set.contains(e)) {
                set.add(e);
                graph.addEdge(vertices[i], vertices[j]);
            }
        }
        return graph;
    }

    /**
     * Returns a random simple bipartite graph with {@code V1} vertices
     * in one partition and {@code V2} vertices in the other.
     * The vertices are assigned to the two partitions uniformly at random.
     * Each pair of vertices in opposite partitions is connected by an edge
     * independently with probability {@code p}.
     *
     * @param V1 the number of vertices in one partition
     * @param V2 the number of vertices in the other partition
     * @param p the probability of including each edge across the bipartition
     * @return a random simple bipartite graph
     * @throws IllegalArgumentException unless {@code 0 <= p <= 1}
     * @throws IllegalArgumentException if either partition size is negative
     */
    public static Graph bipartite(int V1, int V2, double p) {
        if (!(p >= 0.0 && p <= 1.0)) {
            throw new IllegalArgumentException("Probability must be between 0 and 1");
        }
        if (V1 < 0 || V2 < 0) throw new IllegalArgumentException("Partition sizes must be nonnegative");
        int[] vertices = new int[V1 + V2];
        for (int i = 0; i < V1 + V2; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);
        Graph graph = new Graph(V1 + V2);
        for (int i = 0; i < V1; i++)
            for (int j = 0; j < V2; j++)
                if (StdRandom.bernoulli(p))
                    graph.addEdge(vertices[i], vertices[V1+j]);
        return graph;
    }

    /**
     * Returns a path graph on {@code V} vertices.
     *
     * @param V the number of vertices in the path
     * @return a path graph on {@code V} vertices
     */
    public static Graph path(int V) {
        Graph graph = new Graph(V);
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);
        for (int i = 0; i < V-1; i++) {
            graph.addEdge(vertices[i], vertices[i+1]);
        }
        return graph;
    }

    /**
     * Returns a complete binary tree graph on {@code V} vertices.
     *
     * @param V the number of vertices in the binary tree
     * @return a complete binary tree graph on {@code V} vertices
     */
    public static Graph binaryTree(int V) {
        Graph graph = new Graph(V);
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);
        for (int i = 1; i < V; i++) {
            graph.addEdge(vertices[i], vertices[(i-1)/2]);
        }
        return graph;
    }

    /**
     * Returns a cycle graph on {@code V} vertices.
     *
     * @param V the number of vertices in the cycle
     * @return a cycle graph on {@code V} vertices
     * @throws IllegalArgumentException if {@code V} is not positive
     */
    public static Graph cycle(int V) {
        if (V < 1) throw new IllegalArgumentException("Number of vertices must be positive");
        Graph graph = new Graph(V);
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);
        for (int i = 0; i < V-1; i++) {
            graph.addEdge(vertices[i], vertices[i+1]);
        }
        graph.addEdge(vertices[V-1], vertices[0]);
        return graph;
    }

    /**
     * Returns an Eulerian cycle graph on {@code V} vertices.
     *
     * @param  V the number of vertices in the cycle
     * @param  E the number of edges in the cycle
     * @return a graph that is an Eulerian cycle on {@code V} vertices
     *         and {@code E} edges
     * @throws IllegalArgumentException if either {@code V <= 0} or {@code E <= 0}
     */
    public static Graph eulerianCycle(int V, int E) {
        if (E <= 0)
            throw new IllegalArgumentException("An Eulerian cycle must have at least one edge");
        if (V <= 0)
            throw new IllegalArgumentException("An Eulerian cycle must have at least one vertex");
        Graph graph = new Graph(V);
        int[] vertices = new int[E];
        for (int i = 0; i < E; i++)
            vertices[i] = StdRandom.uniformInt(V);
        for (int i = 0; i < E-1; i++) {
            graph.addEdge(vertices[i], vertices[i+1]);
        }
        graph.addEdge(vertices[E-1], vertices[0]);
        return graph;
    }

    /**
     * Returns an Eulerian path graph on {@code V} vertices.
     *
     * @param  V the number of vertices in the path
     * @param  E the number of edges in the path
     * @return a graph that is an Eulerian path on {@code V} vertices
     *         and {@code E} edges
     * @throws IllegalArgumentException if either {@code V <= 0} or {@code E < 0}
     */
    public static Graph eulerianPath(int V, int E) {
        if (E < 0)
            throw new IllegalArgumentException("negative number of edges");
        if (V <= 0)
            throw new IllegalArgumentException("An Eulerian path must have at least one vertex");
        Graph graph = new Graph(V);
        int[] vertices = new int[E+1];
        for (int i = 0; i < E+1; i++)
            vertices[i] = StdRandom.uniformInt(V);
        for (int i = 0; i < E; i++) {
            graph.addEdge(vertices[i], vertices[i+1]);
        }
        return graph;
    }

    /**
     * Returns a wheel graph on {@code V} vertices.
     *
     * @param V the number of vertices in the wheel
     * @return a wheel graph on {@code V} vertices: a single vertex connected to
     *     every vertex in a cycle on {@code V-1} vertices
     */
    public static Graph wheel(int V) {
        if (V <= 1) throw new IllegalArgumentException("Number of vertices must be at least 2");
        Graph graph = new Graph(V);
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);

        // simple cycle on V-1 vertices
        for (int i = 1; i < V-1; i++) {
            graph.addEdge(vertices[i], vertices[i+1]);
        }
        graph.addEdge(vertices[V-1], vertices[1]);

        // connect vertices[0] to every vertex on cycle
        for (int i = 1; i < V; i++) {
            graph.addEdge(vertices[0], vertices[i]);
        }

        return graph;
    }

    /**
     * Returns a star graph on {@code V} vertices.
     *
     * @param V the number of vertices in the star
     * @return a star graph on {@code V} vertices: a single vertex connected to
     *     every other vertex
     */
    public static Graph star(int V) {
        if (V <= 0) throw new IllegalArgumentException("Number of vertices must be at least 1");
        Graph graph = new Graph(V);
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);

        // connect vertices[0] to every other vertex
        for (int i = 1; i < V; i++) {
            graph.addEdge(vertices[0], vertices[i]);
        }

        return graph;
    }

    /**
     * Returns a random {@code k}-regular graph on {@code V} vertices
     * (not necessarily simple).
     * Each vertex contributes {@code k} edge ends, and the method chooses
     * a pairing of all edge ends uniformly at random. The resulting graph
     * may contain self-loops and parallel edges. Different {@code k}-regular
     * graphs can occur with different probabilities.
     *
     * @param V the number of vertices in the graph
     * @param k the degree of each vertex
     * @return a random {@code k}-regular multigraph on {@code V} vertices
     * @throws IllegalArgumentException if {@code V} or {@code k} is negative
     * @throws IllegalArgumentException if {@code V * k} is odd
     */
    public static Graph regular(int V, int k) {
        if (k < 0) throw new IllegalArgumentException("Degree must be nonnegative");
        if (V*k % 2 != 0) throw new IllegalArgumentException("Number of vertices * k must be even");
        Graph graph = new Graph(V);

        // create k copies of each vertex
        int[] vertices = new int[V*k];
        for (int v = 0; v < V; v++) {
            for (int j = 0; j < k; j++) {
                vertices[v + V*j] = v;
            }
        }

        // pick a random perfect matching
        StdRandom.shuffle(vertices);
        for (int i = 0; i < V*k/2; i++) {
            graph.addEdge(vertices[2*i], vertices[2*i + 1]);
        }
        return graph;
    }

    // http://www.proofwiki.org/wiki/Labeled_Tree_from_Prüfer_Sequence
    // http://citeseerx.ist.psu.edu/viewdoc/download?doi=10.1.1.36.6484&rep=rep1&type=pdf
    /**
     * Returns a uniformly random tree on {@code V} vertices.
     * This algorithm uses a Prufer sequence and takes time proportional to <em>V log V</em>.
     * With assertions enabled, checking the heap invariant in
     * {@link MinPQ} increases the worst-case running time to
     * &Theta;(<em>V</em><sup>2</sup>).
     *
     * @param V the number of vertices in the tree
     * @return a uniformly random tree on {@code V} vertices
     * @throws IllegalArgumentException if {@code V} is not positive
     */
    public static Graph tree(int V) {
        if (V < 1) throw new IllegalArgumentException("Number of vertices must be positive");
        Graph graph = new Graph(V);

        // special case
        if (V == 1) return graph;

        // Cayley's theorem: there are V^(V-2) labeled trees on V vertices
        // Prufer sequence: sequence of V-2 values between 0 and V-1
        // Prufer's proof of Cayley's theorem: Prufer sequences are in 1-1
        // with labeled trees on V vertices
        int[] prufer = new int[V-2];
        for (int i = 0; i < V-2; i++)
            prufer[i] = StdRandom.uniformInt(V);

        // degree of vertex v = 1 + number of times it appears in Prufer sequence
        int[] degree = new int[V];
        for (int v = 0; v < V; v++)
            degree[v] = 1;
        for (int i = 0; i < V-2; i++)
            degree[prufer[i]]++;

        // pq contains all vertices of degree 1
        MinPQ<Integer> pq = new MinPQ<Integer>();
        for (int v = 0; v < V; v++)
            if (degree[v] == 1) pq.insert(v);

        // repeatedly delMin() degree 1 vertex that has the minimum index
        for (int i = 0; i < V-2; i++) {
            int v = pq.delMin();
            graph.addEdge(v, prufer[i]);
            degree[v]--;
            degree[prufer[i]]--;
            if (degree[prufer[i]] == 1) pq.insert(prufer[i]);
        }
        graph.addEdge(pq.delMin(), pq.delMin());
        return graph;
    }

    /**
     * Unit tests the {@code GraphGenerator} library.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        int V = Integer.parseInt(args[0]);
        int E = Integer.parseInt(args[1]);
        if (V < 1) throw new IllegalArgumentException("Number of vertices must be positive");
        int V1 = V/2;
        int V2 = V - V1;
        long  maxBipartiteEdges = (long) V1 * V2;

        StdOut.println("complete graph");
        StdOut.println(complete(V));
        StdOut.println();

        StdOut.println("simple");
        StdOut.println(simple(V, E));
        StdOut.println();

        if (V >= 2) {
            StdOut.println("Erdos-Renyi");
            double p = (double) E / (0.5 * V * (V - 1));
            StdOut.println(simple(V, p));
            StdOut.println();
        }

        StdOut.println("complete bipartite");
        StdOut.println(completeBipartite(V1, V2));
        StdOut.println();

        if (V >= 2 && E <= maxBipartiteEdges) {
            StdOut.println("bipartite");
            StdOut.println(bipartite(V1, V2, E));
            StdOut.println();

            StdOut.println("Erdos-Renyi bipartite");
            double q = (double) E / maxBipartiteEdges;
            StdOut.println(bipartite(V1, V2, q));
            StdOut.println();
        }

        StdOut.println("path");
        StdOut.println(path(V));
        StdOut.println();

        StdOut.println("cycle");
        StdOut.println(cycle(V));
        StdOut.println();

        StdOut.println("binary tree");
        StdOut.println(binaryTree(V));
        StdOut.println();

        StdOut.println("tree");
        StdOut.println(tree(V));
        StdOut.println();

        StdOut.println("4-regular");
        StdOut.println(regular(V, 4));
        StdOut.println();

        StdOut.println("star");
        StdOut.println(star(V));
        StdOut.println();

        if (V >= 2) {
            StdOut.println("wheel");
            StdOut.println(wheel(V));
            StdOut.println();
        }
    }

}

/******************************************************************************
 *  Copyright 2002-2025, Robert Sedgewick and Kevin Wayne.
 *
 *  This file is part of algs4.jar, which accompanies the textbook
 *
 *      Algorithms, 4th edition by Robert Sedgewick and Kevin Wayne,
 *      Addison-Wesley Professional, 2011, ISBN 0-321-57351-X.
 *      http://algs4.cs.princeton.edu
 *
 *
 *  algs4.jar is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  algs4.jar is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with algs4.jar.  If not, see http://www.gnu.org/licenses.
 ******************************************************************************/
