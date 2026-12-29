/******************************************************************************
 *  Compilation:  javac EdgeWeightedDirectedCycle.java
 *  Execution:    java EdgeWeightedDirectedCycle V E F
 *  Dependencies: EdgeWeightedDigraph.java DirectedEdge.java Stack.java
 *
 *  Finds a directed cycle in an edge-weighted digraph.
 *  Runs in O(E + V) time.
 *
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

/**
 *  The {@code EdgeWeightedDirectedCycle} class represents a data type for
 *  determining whether an edge-weighted digraph has a directed cycle.
 *  The <em>hasCycle</em> operation determines whether the edge-weighted
 *  digraph has a directed cycle and, if so, the <em>cycle</em> operation
 *  returns one.
 *  <p>
 *  This implementation uses <em>depth-first search</em>.
 *  The constructor takes &Theta;(<em>V</em> + <em>E</em>) time in the
 *  worst case, where <em>V</em> is the number of vertices and
 *  <em>E</em> is the number of edges.
 *  Each instance method takes &Theta;(1) time.
 *  It uses &Theta;(<em>V</em>) extra space (not including the
 *  edge-weighted digraph).
 *  <p>
 *  See {@link Topological} to compute a topological order if the
 *  edge-weighted digraph is acyclic.
 *  <p>
 *  For additional documentation,
 *  see <a href="https://algs4.cs.princeton.edu/44sp">Section 4.4</a> of
 *  <i>Algorithms, 4th Edition</i> by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public class EdgeWeightedDirectedCycle {
    private boolean[] marked;             // marked[v] = has vertex v been marked?
    private DirectedEdge[] edgeTo;        // edgeTo[v] = previous edge on path to v
    private boolean[] onStack;            // onStack[v] = is vertex on the stack?
    private Stack<DirectedEdge> cycle;    // directed cycle (or null if no such cycle)

    /**
     * Determines whether the edge-weighted digraph has a directed cycle and,
     * if so, finds such a cycle.
     * @param digraph the edge-weighted digraph
     */
    public EdgeWeightedDirectedCycle(EdgeWeightedDigraph digraph) {
        marked  = new boolean[digraph.V()];
        onStack = new boolean[digraph.V()];
        edgeTo  = new DirectedEdge[digraph.V()];
        for (int v = 0; v < digraph.V(); v++)
            if (!marked[v]) dfs(digraph, v);

        // check that the reported cycle is valid
        assert check(digraph);
    }

    // run DFS and find a directed cycle (if one exists)
    private void dfs(EdgeWeightedDigraph digraph, int v) {
        onStack[v] = true;
        marked[v] = true;
        for (DirectedEdge e : digraph.adj(v)) {
            int w = e.to();

            // short circuit if directed cycle found
            if (cycle != null) return;

            // found new vertex, so recur
            else if (!marked[w]) {
                edgeTo[w] = e;
                dfs(digraph, w);
            }

            // trace back directed cycle
            else if (onStack[w]) {
                cycle = new Stack<DirectedEdge>();

                DirectedEdge f = e;
                while (f.from() != w) {
                    cycle.push(f);
                    f = edgeTo[f.from()];
                }
                cycle.push(f);

                return;
            }
        }

        onStack[v] = false;
    }

    /**
     * Does the edge-weighted digraph have a directed cycle?
     * @return {@code true} if the edge-weighted digraph has a directed cycle,
     * {@code false} otherwise
     */
    public boolean hasCycle() {
        return cycle != null;
    }

    /**
     * Returns a directed cycle if the edge-weighted digraph has a directed cycle,
     * and {@code null} otherwise.
     * @return a directed cycle (as an iterable) if the edge-weighted digraph
     *    has a directed cycle, and {@code null} otherwise
     */
    public Iterable<DirectedEdge> cycle() {
        return cycle;
    }


    // check that the reported cycle is a simple directed cycle in G
    private boolean check(EdgeWeightedDigraph G) {
        if (!hasCycle()) return true;
        if (cycle.isEmpty()) return false;

        boolean[] seen = new boolean[G.V()];
        DirectedEdge first = null;
        DirectedEdge last = null;
        for (DirectedEdge e : cycle()) {
            if (e == null) return false;
            int v = e.from();
            if (v < 0 || v >= G.V()) return false;
            if (seen[v]) return false;
            seen[v] = true;

            // check that e is an edge of G
            boolean found = false;
            for (DirectedEdge f : G.adj(v)) {
                if (e == f) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;

            // check that consecutive edges are incident
            if (first == null) first = e;
            else if (last.to() != v) return false;
            last = e;
        }
        return last.to() == first.from();
    }

    /**
     * Unit tests the {@code EdgeWeightedDirectedCycle} data type.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {

        // create random DAG with V vertices and E edges; then add F random edges
        int V = Integer.parseInt(args[0]);
        int E = Integer.parseInt(args[1]);
        int F = Integer.parseInt(args[2]);

        if (V < 0 || E < 0 || F < 0) {
            throw new IllegalArgumentException("V, E, and F must be nonnegative");
        }
        if (V < 2 && E > 0) {
            throw new IllegalArgumentException("a DAG with an edge needs at least two vertices");
        }
        if (V == 0 && F > 0) {
            throw new IllegalArgumentException("a digraph with an edge needs at least one vertex");
        }


        EdgeWeightedDigraph digraph = new EdgeWeightedDigraph(V);
        int[] vertices = StdRandom.permutation(V);
        for (int i = 0; i < E; i++) {
            int v, w;
            do {
                v = StdRandom.uniformInt(V);
                w = StdRandom.uniformInt(V);
            } while (v >= w);
            double weight = StdRandom.uniformDouble(0.0, 1.0);
            digraph.addEdge(new DirectedEdge(vertices[v], vertices[w], weight));
        }

        // add F extra edges
        for (int i = 0; i < F; i++) {
            int v = StdRandom.uniformInt(V);
            int w = StdRandom.uniformInt(V);
            double weight = StdRandom.uniformDouble(0.0, 1.0);
            digraph.addEdge(new DirectedEdge(v, w, weight));
        }

        StdOut.println(digraph);

        // find a directed cycle
        EdgeWeightedDirectedCycle finder = new EdgeWeightedDirectedCycle(digraph);
        if (finder.hasCycle()) {
            StdOut.print("directed cycle: ");
            for (DirectedEdge e : finder.cycle()) {
                StdOut.print(e + " ");
            }
            StdOut.println();
        }

        // no directed cycle
        else {
            StdOut.println("No directed cycle");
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
