/******************************************************************************
 *  Compilation:  javac BreadthFirstDirectedPaths.java
 *  Execution:    java BreadthFirstDirectedPaths digraph.txt s
 *  Dependencies: Digraph.java Queue.java Stack.java
 *  Data files:   https://algs4.cs.princeton.edu/42digraph/tinyDG.txt
 *                https://algs4.cs.princeton.edu/42digraph/mediumDG.txt
 *                https://algs4.cs.princeton.edu/42digraph/largeDG.txt
 *
 *  Run breadth-first search on a digraph.
 *  Runs in O(E + V) time.
 *
 *  % java BreadthFirstDirectedPaths tinyDG.txt 3
 *  3 to 0 (2):  3->2->0
 *  3 to 1 (3):  3->2->0->1
 *  3 to 2 (1):  3->2
 *  3 to 3 (0):  3
 *  3 to 4 (2):  3->5->4
 *  3 to 5 (1):  3->5
 *  3 to 6 (-):  no directed path
 *  3 to 7 (-):  no directed path
 *  3 to 8 (-):  no directed path
 *  3 to 9 (-):  no directed path
 *  3 to 10 (-):  no directed path
 *  3 to 11 (-):  no directed path
 *  3 to 12 (-):  no directed path
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

/**
 *  The {@code BreadthFirstDirectedPaths} class represents a data type for
 *  finding shortest paths (number of edges) from a source vertex <em>s</em>
 *  (or set of source vertices) to every other vertex in the digraph.
 *  <p>
 *  This implementation uses breadth-first search.
 *  The single-source constructor takes &Theta;(<em>V</em> + <em>E</em>)
 *  time in the worst case, where <em>V</em> is the number of vertices
 *  and <em>E</em> is the number of edges. The multiple-source constructor
 *  also makes one pass through the supplied source vertices, including
 *  repeated entries.
 *  The {@code pathTo()} method takes time proportional to the number of
 *  vertices in the returned path, or constant time if no path exists.
 *  Each other instance method takes constant time.
 *  It uses &Theta;(<em>V</em>) extra space (not including the digraph).
 *  <p>
 *  For additional documentation,
 *  see <a href="https://algs4.cs.princeton.edu/42digraph">Section 4.2</a> of
 *  <i>Algorithms, 4th Edition</i> by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public class BreadthFirstDirectedPaths {
    private static final int INFINITY = Integer.MAX_VALUE;
    private boolean[] marked;  // marked[v] = is there an s->v path?
    private int[] edgeTo;      // edgeTo[v] = last edge on shortest s->v path
    private int[] distTo;      // distTo[v] = length of shortest s->v path

    /**
     * Computes the shortest path from {@code s} to every other vertex in {@code digraph}.
     * @param digraph the digraph
     * @param s the source vertex
     * @throws IllegalArgumentException unless {@code 0 <= s < V}
     */
    public BreadthFirstDirectedPaths(Digraph digraph, int s) {
        marked = new boolean[digraph.V()];
        distTo = new int[digraph.V()];
        edgeTo = new int[digraph.V()];
        for (int v = 0; v < digraph.V(); v++)
            distTo[v] = INFINITY;
        validateVertex(s);
        bfs(digraph, s);
    }

    /**
     * Computes the shortest path from any one of the source vertices in {@code sources}
     * to every other vertex in {@code digraph}.
     * @param digraph the digraph
     * @param sources the source vertices
     * @throws IllegalArgumentException if {@code sources} is {@code null}
     * @throws IllegalArgumentException if {@code sources} contains no vertices
     * @throws IllegalArgumentException unless each vertex {@code v} in
     *         {@code sources} satisfies {@code 0 <= v < V}
     */
    public BreadthFirstDirectedPaths(Digraph digraph, Iterable<Integer> sources) {
        marked = new boolean[digraph.V()];
        distTo = new int[digraph.V()];
        edgeTo = new int[digraph.V()];
        for (int v = 0; v < digraph.V(); v++)
            distTo[v] = INFINITY;
        bfs(digraph, sources);
    }

    // BFS from single source
    private void bfs(Digraph digraph, int s) {
        Queue<Integer> queue = new Queue<Integer>();
        marked[s] = true;
        distTo[s] = 0;
        queue.enqueue(s);
        while (!queue.isEmpty()) {
            int v = queue.dequeue();
            for (int w : digraph.adj(v)) {
                if (!marked[w]) {
                    edgeTo[w] = v;
                    distTo[w] = distTo[v] + 1;
                    marked[w] = true;
                    queue.enqueue(w);
                }
            }
        }

        assert check(digraph, s);
    }

    // BFS from multiple sources
    private void bfs(Digraph digraph, Iterable<Integer> sources) {
        if (sources == null) throw new IllegalArgumentException("sources is null");
        Queue<Integer> queue = new Queue<Integer>();
        for (Integer s : sources) {
            if (s == null) throw new IllegalArgumentException("a source vertex is null");
            validateVertex(s);
            if (marked[s]) continue;   // in case vertex appears more than once
            marked[s] = true;
            distTo[s] = 0;
            queue.enqueue(s);
        }

        if (queue.isEmpty()) throw new IllegalArgumentException("zero source vertices");

        while (!queue.isEmpty()) {
            int v = queue.dequeue();
            for (int w : digraph.adj(v)) {
                if (!marked[w]) {
                    edgeTo[w] = v;
                    distTo[w] = distTo[v] + 1;
                    marked[w] = true;
                    queue.enqueue(w);
                }
            }
        }
    }

    /**
     * Is there a directed path from the source {@code s} (or sources) to vertex {@code v}?
     * @param v the vertex
     * @return {@code true} if there is a directed path, {@code false} otherwise
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     */
    public boolean hasPathTo(int v) {
        validateVertex(v);
        return marked[v];
    }

    /**
     * Returns the number of edges in a shortest path from the source {@code s}
     * (or sources) to vertex {@code v}.
     * @param v the vertex
     * @return the number of edges in such a shortest path
     *         (or {@code Integer.MAX_VALUE} if there is no such path)
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     */
    public int distTo(int v) {
        validateVertex(v);
        return distTo[v];
    }

    /**
     * Returns a shortest path from {@code s} (or sources) to {@code v}, or
     * {@code null} if no such path.
     * @param v the vertex
     * @return the sequence of vertices on a shortest path, as an Iterable
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     */
    public Iterable<Integer> pathTo(int v) {
        validateVertex(v);

        if (!hasPathTo(v)) return null;
        Stack<Integer> path = new Stack<Integer>();
        int x;
        for (x = v; distTo[x] != 0; x = edgeTo[x])
            path.push(x);
        path.push(x);
        return path;
    }

    // throw an IllegalArgumentException unless {@code 0 <= v < V}
    private void validateVertex(int v) {
        int V = marked.length;
        if (v < 0 || v >= V)
            throw new IllegalArgumentException("vertex " + v + " is not between 0 and " + (V-1));
    }


    // check optimality conditions for a single source
    // (no current check for multiple sources)
    private boolean check(Digraph digraph, int s) {

        // check that the distance from s to itself is 0
        if (distTo[s] != 0) {
            StdOut.println("distance of source " + s + " to itself = " + distTo[s]);
            return false;
        }

        // check that marked[] and distTo[] are consistent
        for (int v = 0; v < digraph.V(); v++) {
            boolean finite = distTo[v] != INFINITY;
            if (marked[v] != finite) {
                StdOut.println("marked[" + v + "] = " + marked[v]);
                StdOut.println("distTo[" + v + "] = " + distTo[v]);
                return false;
            }
        }

        // check that for each edge v->w, distTo[w] <= distTo[v] + 1
        // provided v is reachable from s
        for (int v = 0; v < digraph.V(); v++) {
            if (!hasPathTo(v)) continue;
            for (int w : digraph.adj(v)) {
                if (!hasPathTo(w)) {
                    StdOut.println("edge " + v + "->" + w);
                    StdOut.println("hasPathTo(" + v + ") = " + hasPathTo(v));
                    StdOut.println("hasPathTo(" + w + ") = " + hasPathTo(w));
                    return false;
                }
                if (distTo[w] > distTo[v] + 1) {
                    StdOut.println("edge " + v + "->" + w);
                    StdOut.println("distTo[" + v + "] = " + distTo[v]);
                    StdOut.println("distTo[" + w + "] = " + distTo[w]);
                    return false;
                }
            }
        }

        // record which predecessor edges edgeTo[w]->w are in the digraph
        boolean[] hasParentEdge = new boolean[digraph.V()];
        for (int v = 0; v < digraph.V(); v++) {
            for (int w : digraph.adj(v)) {
                if (edgeTo[w] == v) hasParentEdge[w] = true;
            }
        }

        // check that v = edgeTo[w] satisfies distTo[w] = distTo[v] + 1
        // provided w is reachable from s and w != s
        for (int w = 0; w < digraph.V(); w++) {
            if (!hasPathTo(w) || w == s) continue;
            int v = edgeTo[w];

            // check that v->w is an edge of the digraph
            if (!hasParentEdge[w]) {
                StdOut.println("no edge " + v + "->" + w);
                return false;
            }

            // check that the predecessor is reachable from s
            if (!hasPathTo(v)) {
                StdOut.println("predecessor " + v + " of " + w + " is unreachable from " + s);
                return false;
            }

            // check distance
            if (distTo[w] != distTo[v] + 1) {
                StdOut.println("shortest path edge " + v + "->" + w);
                StdOut.println("distTo[" + v + "] = " + distTo[v]);
                StdOut.println("distTo[" + w + "] = " + distTo[w]);
                return false;
            }
        }

        return true;
    }

    /**
     * Unit tests the {@code BreadthFirstDirectedPaths} data type.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        In in = new In(args[0]);
        Digraph digraph = new Digraph(in);
        // StdOut.println(digraph);

        int s = Integer.parseInt(args[1]);
        BreadthFirstDirectedPaths bfs = new BreadthFirstDirectedPaths(digraph, s);

        for (int v = 0; v < digraph.V(); v++) {
            if (bfs.hasPathTo(v)) {
                StdOut.printf("%d to %d (%d):  ", s, v, bfs.distTo(v));
                for (int x : bfs.pathTo(v)) {
                    if (x == s) StdOut.print(x);
                    else        StdOut.print("->" + x);
                }
                StdOut.println();
            }

            else {
                StdOut.printf("%d to %d (-):  no directed path\n", s, v);
            }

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
