/******************************************************************************
 *  Compilation:  javac LookupCSV.java
 *  Execution:    java LookupCSV file.csv keyField valField
 *  Dependencies: ST.java In.java StdIn.java StdOut.java
 *  Data files:   https://algs4.cs.princeton.edu/35applications/DJIA.csv
 *                https://algs4.cs.princeton.edu/35applications/amino.csv
 *                https://algs4.cs.princeton.edu/35applications/elements.csv
 *                https://algs4.cs.princeton.edu/35applications/ip.csv
 *                https://algs4.cs.princeton.edu/35applications/morse.csv
 *
 *  Reads key-value pairs from two selected columns of a CSV file.
 *  Then reads one key per line from standard input and prints its value.
 *
 *  % java LookupCSV amino.csv 0 3     % java LookupCSV ip.csv 0 1
 *  TTA                                www.google.com
 *  Leucine                            216.239.41.99
 *  ABC
 *  Not found                          % java LookupCSV  DJIA.csv 0 1
 *  TCT                                29-Oct-29
 *  Serine                             252.38
 *                                     20-Oct-87
 *  % java LookupCSV amino.csv 3 0     1738.74
 *  Glycine
 *  GGG
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

/**
 *  The {@code LookupCSV} class reads key-value pairs from two columns
 *  of a file of comma-separated values. It reads one query key per line
 *  from standard input and prints the corresponding value.
 *  <p>
 *  This client assumes one record per line and treats every comma
 *  as a field separator. It does not support quoted fields.
 *  <p>
 *  For additional documentation, see <a href="https://algs4.cs.princeton.edu/35applications">Section 3.5</a> of
 *  <i>Algorithms, 4th Edition</i> by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public class LookupCSV {

    // Do not instantiate.
    private LookupCSV() { }

    public static void main(String[] args) {
        if (args.length != 3) {
            throw new IllegalArgumentException("wrong number of command-line arguments");
        }

        int keyField = Integer.parseInt(args[1]);
        int valField = Integer.parseInt(args[2]);
        if (keyField < 0 || valField < 0) {
            throw new IllegalArgumentException("field indices must be nonnegative");
        }

        // symbol table
        ST<String, String> st = new ST<String, String>();

        // read in the data from CSV file
        try (In in = new In(args[0])) {
            int lineNumber = 0;
            while (in.hasNextLine()) {
                lineNumber++;
                String line = in.readLine();
                String[] tokens = line.split(",", -1);
                if (keyField >= tokens.length || valField >= tokens.length) {
                    throw new IllegalArgumentException("too few fields on line " + lineNumber);
                }
                String key = tokens[keyField];
                String val = tokens[valField];
                st.put(key, val);
            }
        }

        while (StdIn.hasNextLine()) {
            String s = StdIn.readLine();
            if (st.contains(s)) StdOut.println(st.get(s));
            else                StdOut.println("Not found");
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
