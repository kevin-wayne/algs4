/******************************************************************************
 *  Compilation:  javac DigraphGenerator.java
 *  Execution:    java DigraphGenerator V E
 *  Dependencies: Digraph.java
 *
 *  A digraph generator.
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

/**
 *  The {@code DigraphGenerator} class provides static methods for creating
 *  various digraphs, including Erdos-Renyi random digraphs, random DAGs,
 *  random rooted trees, random rooted DAGs, random tournaments, path digraphs,
 *  cycle digraphs, and the complete digraph.
 *  <p>
 *  For additional documentation, see <a href="https://algs4.cs.princeton.edu/42digraph">Section 4.2</a> of
 *  <i>Algorithms, 4th Edition</i> by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public class DigraphGenerator {
    private static final class Edge implements Comparable<Edge> {
        private final int v;
        private final int w;

        private Edge(int v, int w) {
            this.v = v;
            this.w = w;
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
    private DigraphGenerator() { }

    /**
     * Returns a random simple digraph containing {@code V} vertices and {@code E} edges.
     *
     * @param V the number of vertices
     * @param E the number of edges
     * @return a random simple digraph with {@code V} vertices, containing a total
     *     of {@code E} edges
     * @throws IllegalArgumentException if no such simple digraph exists
     */
    public static Digraph simple(int V, int E) {
        if (E > (long) V*(V-1)) throw new IllegalArgumentException("Too many edges");
        if (E < 0)              throw new IllegalArgumentException("Too few edges");
        Digraph digraph = new Digraph(V);
        SET<Edge> set = new SET<Edge>();
        while (digraph.E() < E) {
            int v = StdRandom.uniformInt(V);
            int w = StdRandom.uniformInt(V);
            Edge e = new Edge(v, w);
            if ((v != w) && !set.contains(e)) {
                set.add(e);
                digraph.addEdge(v, w);
            }
        }
        return digraph;
    }

   /**
     * Returns a random simple digraph on {@code V} vertices.
     * For each ordered pair of distinct vertices {@code v} and {@code w},
     * the directed edge {@code v->w} is included independently with
     * probability {@code p}. This is sometimes referred to as the
     * Erdos-Renyi random digraph model.
     * This implementation takes time proportional to <em>V</em><sup>2</sup>,
     * even if {@code p} is small.
     *
     * @param V the number of vertices
     * @param p the probability of including each directed edge
     * @return a random simple digraph on {@code V} vertices
     * @throws IllegalArgumentException unless {@code 0 <= p <= 1}
     */
    public static Digraph simple(int V, double p) {
        if (!(p >= 0.0 && p <= 1.0)) {
            throw new IllegalArgumentException("Probability must be between 0 and 1");
        }
        Digraph digraph = new Digraph(V);
        for (int v = 0; v < V; v++)
            for (int w = 0; w < V; w++)
                if (v != w)
                    if (StdRandom.bernoulli(p))
                        digraph.addEdge(v, w);
        return digraph;
    }

    /**
     * Returns the complete digraph with {@code V} vertices.
     * In a complete digraph, every pair of distinct vertices is connected
     * by two antiparallel edges. There are {@code V*(V-1)} edges.
     *
     * @param V the number of vertices
     * @return the complete digraph with {@code V} vertices
     */
    public static Digraph complete(int V) {
        Digraph digraph = new Digraph(V);
        for (int v = 0; v < V; v++)
            for (int w = 0; w < V; w++)
                    if (v != w) digraph.addEdge(v, w);
        return digraph;
    }

    /**
     * Returns a random simple DAG containing {@code V} vertices and {@code E} edges.
     * Note: it is not uniformly selected at random among all such DAGs.
     *
     * @param V the number of vertices
     * @param E the number of edges
     * @return a random simple DAG with {@code V} vertices, containing a total
     *     of {@code E} edges
     * @throws IllegalArgumentException if no such simple DAG exists
     */
    public static Digraph dag(int V, int E) {
        if (E > (long) V*(V-1) / 2) throw new IllegalArgumentException("Too many edges");
        if (E < 0)                  throw new IllegalArgumentException("Too few edges");
        Digraph digraph = new Digraph(V);
        SET<Edge> set = new SET<Edge>();
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);
        while (digraph.E() < E) {
            int v = StdRandom.uniformInt(V);
            int w = StdRandom.uniformInt(V);
            Edge e = new Edge(v, w);
            if ((v < w) && !set.contains(e)) {
                set.add(e);
                digraph.addEdge(vertices[v], vertices[w]);
            }
        }
        return digraph;
    }

    /**
     * Returns a random tournament digraph with {@code V} vertices. A tournament digraph
     * is a digraph in which, for every pair of vertices, there is one and only one
     * directed edge connecting them. A tournament is an oriented complete graph.
     *
     * @param V the number of vertices
     * @return a random tournament digraph with {@code V} vertices
     */
    public static Digraph tournament(int V) {
        Digraph digraph = new Digraph(V);
        for (int v = 0; v < digraph.V(); v++) {
            for (int w = v+1; w < digraph.V(); w++) {
                if (StdRandom.bernoulli(0.5)) digraph.addEdge(v, w);
                else                          digraph.addEdge(w, v);
            }
        }
        return digraph;
    }

    /**
     * Returns a complete rooted-in DAG with {@code V} vertices.
     * A rooted in-DAG is a DAG in which there is a single vertex
     * reachable from every other vertex. A complete rooted in-DAG
     * has V*(V-1)/2 edges.
     *
     * @param V the number of vertices
     * @return a complete rooted-in DAG with {@code V} vertices
     * @throws IllegalArgumentException if {@code V} is not positive
     */
    public static Digraph completeRootedInDAG(int V) {
        if (V < 1) throw new IllegalArgumentException("Number of vertices must be positive");
        Digraph digraph = new Digraph(V);
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);
        for (int i = 0; i < V; i++)
            for (int j = i+1; j < V; j++)
                 digraph.addEdge(vertices[i], vertices[j]);

        return digraph;
    }

    /**
     * Returns a random rooted-in DAG with {@code V} vertices and {@code E} edges.
     * A rooted in-DAG is a DAG in which there is a single vertex
     * reachable from every other vertex.
     * The DAG returned is not chosen uniformly at random among all such DAGs.
     *
     * @param V the number of vertices
     * @param E the number of edges
     * @return a random rooted-in DAG with {@code V} vertices and {@code E} edges
     * @throws IllegalArgumentException if {@code V} is not positive
     * @throws IllegalArgumentException unless {@code V-1 <= E <= V*(V-1)/2}
     */
    public static Digraph rootedInDAG(int V, int E) {
        if (V < 1) throw new IllegalArgumentException("Number of vertices must be positive");
        if (E > (long) V*(V-1) / 2) throw new IllegalArgumentException("Too many edges");
        if (E < V-1)                throw new IllegalArgumentException("Too few edges");
        Digraph digraph = new Digraph(V);
        SET<Edge> set = new SET<Edge>();

        // fix a topological order
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);

        // one edge pointing from each vertex, other than the root = vertices[V-1]
        for (int v = 0; v < V-1; v++) {
            int w = StdRandom.uniformInt(v+1, V);
            if (E > V - 1) set.add(new Edge(v, w));
            digraph.addEdge(vertices[v], vertices[w]);
        }

        // extra edges beyond V-1
        while (digraph.E() < E) {
            int v = StdRandom.uniformInt(V);
            int w = StdRandom.uniformInt(V);
            Edge e = new Edge(v, w);
            if ((v < w) && !set.contains(e)) {
                set.add(e);
                digraph.addEdge(vertices[v], vertices[w]);
            }
        }
        return digraph;
    }

    /**
     * Returns a complete rooted-out DAG with {@code V} vertices.
     * A rooted-out DAG is a DAG in which every vertex is reachable
     * from a single vertex. A complete rooted-out DAG has V*(V-1)/2 edges.
     *
     * @param V the number of vertices
     * @return a complete rooted-out DAG with {@code V} vertices
     * @throws IllegalArgumentException if {@code V} is not positive
     */
    public static Digraph completeRootedOutDAG(int V) {
        if (V < 1) throw new IllegalArgumentException("Number of vertices must be positive");
        Digraph digraph = new Digraph(V);
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);
        for (int i = 0; i < V; i++)
            for (int j = i+1; j < V; j++)
                 digraph.addEdge(vertices[j], vertices[i]);

        return digraph;
    }

    /**
     * Returns a random rooted-out DAG with {@code V} vertices and {@code E} edges.
     * A rooted-out DAG is a DAG in which every vertex is reachable from a
     * single vertex.
     * The DAG returned is not chosen uniformly at random among all such DAGs.
     *
     * @param V the number of vertices
     * @param E the number of edges
     * @return a random rooted-out DAG with {@code V} vertices and {@code E} edges
     * @throws IllegalArgumentException if {@code V} is not positive
     * @throws IllegalArgumentException unless {@code V-1 <= E <= V*(V-1)/2}
     */
    public static Digraph rootedOutDAG(int V, int E) {
        if (V < 1) throw new IllegalArgumentException("Number of vertices must be positive");
        if (E > (long) V*(V-1) / 2) throw new IllegalArgumentException("Too many edges");
        if (E < V-1)                throw new IllegalArgumentException("Too few edges");
        Digraph digraph = new Digraph(V);
        SET<Edge> set = new SET<Edge>();

        // fix a reverse topological order
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);

        // one edge pointing to each vertex, other than the root = vertices[V-1]
        for (int v = 0; v < V-1; v++) {
            int w = StdRandom.uniformInt(v+1, V);
            if (E > V - 1) set.add(new Edge(w, v));
            digraph.addEdge(vertices[w], vertices[v]);
        }

        // extra edges beyond V-1
        while (digraph.E() < E) {
            int v = StdRandom.uniformInt(V);
            int w = StdRandom.uniformInt(V);
            Edge e = new Edge(w, v);
            if ((v < w) && !set.contains(e)) {
                set.add(e);
                digraph.addEdge(vertices[w], vertices[v]);
            }
        }
        return digraph;
    }

    /**
     * Returns a random rooted-in tree with {@code V} vertices.
     * A rooted in-tree is an oriented tree in which there is a single vertex
     * reachable from every other vertex.
     * The tree returned is not chosen uniformly at random among all such trees.
     *
     * @param V the number of vertices
     * @return a random rooted-in tree with {@code V} vertices
     * @throws IllegalArgumentException if {@code V} is not positive
     */
    public static Digraph rootedInTree(int V) {
        return rootedInDAG(V, V-1);
    }

    /**
     * Returns a random rooted-out tree with {@code V} vertices. A rooted-out tree
     * is an oriented tree in which each vertex is reachable from a single vertex.
     * It is also known as a <em>arborescence</em> or <em>branching</em>.
     * The tree returned is not chosen uniformly at random among all such trees.
     *
     * @param V the number of vertices
     * @return a random rooted-out tree with {@code V} vertices
     * @throws IllegalArgumentException if {@code V} is not positive
     */
    public static Digraph rootedOutTree(int V) {
        return rootedOutDAG(V, V-1);
    }

    /**
     * Returns a path digraph with {@code V} vertices.
     *
     * @param V the number of vertices in the path
     * @return a digraph that is a directed path with {@code V} vertices
     */
    public static Digraph path(int V) {
        Digraph digraph = new Digraph(V);
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);
        for (int i = 0; i < V-1; i++) {
            digraph.addEdge(vertices[i], vertices[i+1]);
        }
        return digraph;
    }

    /**
     * Returns a complete binary tree digraph with {@code V} vertices.
     *
     * @param V the number of vertices in the binary tree
     * @return a digraph that is a complete binary tree with {@code V} vertices
     */
    public static Digraph binaryTree(int V) {
        Digraph digraph = new Digraph(V);
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);
        for (int i = 1; i < V; i++) {
            digraph.addEdge(vertices[i], vertices[(i-1)/2]);
        }
        return digraph;
    }

    /**
     * Returns a cycle digraph with {@code V} vertices.
     *
     * @param V the number of vertices in the cycle
     * @return a digraph that is a directed cycle with {@code V} vertices
     * @throws IllegalArgumentException if {@code V} is not positive
     */
    public static Digraph cycle(int V) {
        if (V < 1) throw new IllegalArgumentException("Number of vertices must be positive");
        Digraph digraph = new Digraph(V);
        int[] vertices = new int[V];
        for (int i = 0; i < V; i++)
            vertices[i] = i;
        StdRandom.shuffle(vertices);
        for (int i = 0; i < V-1; i++) {
            digraph.addEdge(vertices[i], vertices[i+1]);
        }
        digraph.addEdge(vertices[V-1], vertices[0]);
        return digraph;
    }

    /**
     * Returns an Eulerian cycle digraph with {@code V} vertices.
     *
     * @param  V the number of vertices in the cycle
     * @param  E the number of edges in the cycle
     * @return a digraph that is a directed Eulerian cycle with {@code V} vertices
     *         and {@code E} edges
     * @throws IllegalArgumentException if either {@code V <= 0} or {@code E <= 0}
     */
    public static Digraph eulerianCycle(int V, int E) {
        if (E <= 0)
            throw new IllegalArgumentException("An Eulerian cycle must have at least one edge");
        if (V <= 0)
            throw new IllegalArgumentException("An Eulerian cycle must have at least one vertex");
        Digraph digraph = new Digraph(V);
        int[] vertices = new int[E];
        for (int i = 0; i < E; i++)
            vertices[i] = StdRandom.uniformInt(V);
        for (int i = 0; i < E-1; i++) {
            digraph.addEdge(vertices[i], vertices[i+1]);
        }
        digraph.addEdge(vertices[E-1], vertices[0]);
        return digraph;
    }

    /**
     * Returns an Eulerian path digraph with {@code V} vertices.
     *
     * @param  V the number of vertices in the path
     * @param  E the number of edges in the path
     * @return a digraph that is a directed Eulerian path with {@code V} vertices
     *         and {@code E} edges
     * @throws IllegalArgumentException if either {@code V <= 0} or {@code E < 0}
     */
    public static Digraph eulerianPath(int V, int E) {
        if (E < 0)
            throw new IllegalArgumentException("negative number of edges");
        if (V <= 0)
            throw new IllegalArgumentException("An Eulerian path must have at least one vertex");
        Digraph digraph = new Digraph(V);
        int[] vertices = new int[E+1];
        for (int i = 0; i < E+1; i++)
            vertices[i] = StdRandom.uniformInt(V);
        for (int i = 0; i < E; i++) {
            digraph.addEdge(vertices[i], vertices[i+1]);
        }
        return digraph;
    }

   /**
     * Returns a random simple digraph with {@code V} vertices, {@code E} edges,
     * and exactly {@code c} strong components. The vertices are randomly
     * assigned integer labels between {@code 0} and {@code c-1} (corresponding to
     * strong components), with each label used at least once.
     * The vertices with each label are connected by an in-tree and an
     * out-tree with the same root. Additional edges are chosen at random, either
     * between vertices with the same label or from a vertex with a smaller label
     * to a vertex with a larger label.
     *
     * @param V the number of vertices
     * @param E the number of edges
     * @param c the number of strong components
     * @return a random simple digraph with {@code V} vertices and
     *         {@code E} edges, with {@code c} strong components
     * @throws IllegalArgumentException unless {@code 1 <= c <= V} and
     *         {@code 2*(V-c) <= E <= V*(V-1)/2}
     */
    public static Digraph strong(int V, int E, int c) {
        if (c > V || c <= 0)
            throw new IllegalArgumentException("Number of components must be between 1 and V");
        if (E <  2L * (V - c))
            throw new IllegalArgumentException("Number of edges must be at least 2(V-c)");
        if (E > (long) V * (V - 1) / 2)
            throw new IllegalArgumentException("Too many edges");

        Digraph digraph = new Digraph(V);
        SET<Edge> set = new SET<Edge>();

        // Use every component label at least once.
        int[] label = new int[V];
        for (int v = 0; v < c; v++)
            label[v] = v;
        for (int v = c; v < V; v++)
            label[v] = StdRandom.uniformInt(c);
        StdRandom.shuffle(label);

        // Group the vertices by component label.
        int[] size = new int[c];
        for (int v = 0; v < V; v++)
            size[label[v]]++;

        int[][] component = new int[c][];
        for (int i = 0; i < c; i++)
            component[i] = new int[size[i]];

        int[] next = new int[c];
        for (int v = 0; v < V; v++) {
            int i = label[v];
            component[i][next[i]] = v;
            next[i]++;
        }

        for (int i = 0; i < c; i++) {
            int[] vertices = component[i];
            int count = vertices.length;
            StdRandom.shuffle(vertices);

            // Build an out-tree rooted at vertices[count - 1].
            for (int v = 0; v < count - 1; v++) {
                int w = StdRandom.uniformInt(v + 1, count);
                Edge e = new Edge(vertices[w], vertices[v]);
                set.add(e);
                digraph.addEdge(e.v, e.w);
            }

            // Build an in-tree with the same root.
            for (int v = 0; v < count - 1; v++) {
                int w = StdRandom.uniformInt(v + 1, count);
                Edge e = new Edge(vertices[v], vertices[w]);
                set.add(e);
                digraph.addEdge(e.v, e.w);
            }
        }

        // Edges between components go only from smaller to larger labels.
        while (digraph.E() < E) {
            int v = StdRandom.uniformInt(V);
            int w = StdRandom.uniformInt(V);
            Edge e = new Edge(v, w);
            if (!set.contains(e) && v != w && label[v] <= label[w]) {
                set.add(e);
                digraph.addEdge(v, w);
            }
        }

        return digraph;
    }

    /**
     * Unit tests the {@code DigraphGenerator} library.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        int V = Integer.parseInt(args[0]);
        int E = Integer.parseInt(args[1]);
        if (V < 1) throw new IllegalArgumentException("Number of vertices must be positive");
        long maxDAGEdges = (long) V * (V - 1) / 2;

        StdOut.println("complete graph");
        StdOut.println(complete(V));
        StdOut.println();

        StdOut.println("simple");
        StdOut.println(simple(V, E));
        StdOut.println();

        StdOut.println("path");
        StdOut.println(path(V));
        StdOut.println();

        StdOut.println("cycle");
        StdOut.println(cycle(V));
        StdOut.println();

        StdOut.println("Eulerian path");
        StdOut.println(eulerianPath(V, E));
        StdOut.println();

        if (E > 0) {
            StdOut.println("Eulerian cycle");
            StdOut.println(eulerianCycle(V, E));
            StdOut.println();
        }

        StdOut.println("binary tree");
        StdOut.println(binaryTree(V));
        StdOut.println();

        StdOut.println("tournament");
        StdOut.println(tournament(V));
        StdOut.println();

        if (E <= maxDAGEdges) {
            StdOut.println("DAG");
            StdOut.println(dag(V, E));
            StdOut.println();
        }

        if (E >= V - 1 && E <= maxDAGEdges) {
            StdOut.println("rooted-in DAG");
            StdOut.println(rootedInDAG(V, E));
            StdOut.println();

            StdOut.println("rooted-out DAG");
            StdOut.println(rootedOutDAG(V, E));
            StdOut.println();
        }

        StdOut.println("rooted-in tree");
        StdOut.println(rootedInTree(V));
        StdOut.println();

        StdOut.println("rooted-out tree");
        StdOut.println(rootedOutTree(V));
        StdOut.println();

        if (V >= 3 && E >= 2 * (V - 3) && E <= maxDAGEdges) {
            StdOut.println("3 strong components");
            StdOut.println(strong(V, E, 3));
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
