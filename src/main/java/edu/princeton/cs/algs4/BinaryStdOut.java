/******************************************************************************
 *  Compilation:  javac BinaryStdOut.java
 *  Execution:    java BinaryStdOut n > output.bin
 *  Dependencies: none
 *
 *  Write binary data to standard output, either one 1-bit boolean,
 *  one 8-bit byte or char, one 16-bit short, one 32-bit int or float,
 *  or one 64-bit long or double at a time.
 *
 *  The bytes written are not aligned.
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;

/**
 *  The {@code BinaryStdOut} class provides static methods for converting
 *  primitive type variables ({@code boolean}, {@code byte}, {@code char},
 *  {@code short}, {@code int}, {@code long}, {@code float}, and
 *  {@code double}) to sequences of bits and writing them to standard output.
 *  Uses big-endian (most-significant byte first).
 *  <p>
 *  The client must {@code flush()} the output stream when finished writing bits.
 *  <p>
 *  When writing through a {@link PrintStream}, such as {@code System.out},
 *  an interrupted write may lose data without throwing an exception.
 *  The {@code PrintStream} may handle an {@link java.io.InterruptedIOException}
 *  by setting the current thread's interrupt status without setting
 *  its error flag.
 *  <p>
 *  The client should not intermix calls to {@code BinaryStdOut} with calls
 *  to {@code StdOut} or {@code System.out}; otherwise unexpected behavior
 *  will result.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public final class BinaryStdOut {
    private static BufferedOutputStream out;  // output stream (standard output)
    private static PrintStream standardOutput;
    private static int buffer;                // 8-bit buffer of bits to write
    private static int n;                     // number of bits remaining in buffer
    private static boolean isInitialized;     // has BinaryStdOut been called for first time?

    // don't instantiate
    private BinaryStdOut() { }

    // has BinaryStdOut already closed the current standard output stream?
    private static boolean isClosed() {
        return !isInitialized && standardOutput != null && standardOutput == System.out;
    }

    // initialize BinaryStdOut
    private static void initialize() {
        ensureOpen();
        standardOutput = System.out;
        out = new BufferedOutputStream(standardOutput);
        buffer = 0;
        n = 0;
        isInitialized = true;
    }

    private static void ensureOpen() {
        if (isClosed()) {
            throw new UncheckedIOException(new IOException("standard output is closed"));
        }
    }

   /**
     * Writes the specified bit to standard output.
     */
    private static void writeBit(boolean bit) {
        if (!isInitialized) initialize();

        // add bit to buffer
        buffer <<= 1;
        if (bit) buffer |= 1;

        // if buffer is full (8 bits), write out as a single byte
        n++;
        if (n == 8) clearBuffer();
    }

   /**
     * Writes the 8-bit byte to standard output.
     */
    private static void writeByte(int x) {
        if (!isInitialized) initialize();

        assert x >= 0 && x < 256;

        // optimized if byte-aligned
        if (n == 0) {
            try {
                out.write(x);
            }
            catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            return;
        }

        // otherwise write one bit at a time
        for (int i = 0; i < 8; i++) {
            boolean bit = ((x >>> (8 - i - 1)) & 1) == 1;
            writeBit(bit);
        }
    }

    // write out any remaining bits in buffer to standard output, padding with 0s
    private static void clearBuffer() {
        if (!isInitialized) initialize();

        if (n == 0) return;
        int paddedByte = buffer << (8 - n);
        try {
            out.write(paddedByte);
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        n = 0;
        buffer = 0;
    }

    private static void checkForError() {
        if (standardOutput.checkError()) {
            throw new UncheckedIOException(new IOException("error writing to standard output"));
        }
    }

   /**
     * Flushes standard output, padding 0s if number of bits written so far
     * is not a multiple of 8.
     */
    public static void flush() {
        clearBuffer();
        try {
            out.flush();
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        checkForError();
    }

   /**
     * Flushes and closes standard output. Once standard output is closed, you can no
     * longer write bits to it.
     */
    public static void close() {
        if (isClosed()) return;
        if (!isInitialized) initialize();
        try (BufferedOutputStream stream = out) {
            flush();
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        finally {
            isInitialized = false;
        }
        checkForError();
    }


   /**
     * Writes the specified bit to standard output.
     * @param x the {@code boolean} to write.
     */
    public static void write(boolean x) {
        writeBit(x);
    }

   /**
     * Writes the 8-bit byte to standard output.
     * @param x the {@code byte} to write.
     */
    public static void write(byte x) {
        writeByte(x & 0xff);
    }

   /**
     * Writes the 32-bit int to standard output.
     * @param x the {@code int} to write.
     */
    public static void write(int x) {
        writeByte((x >>> 24) & 0xff);
        writeByte((x >>> 16) & 0xff);
        writeByte((x >>>  8) & 0xff);
        writeByte((x >>>  0) & 0xff);
    }

   /**
     * Writes {@code x} to standard output using {@code r} bits.
     * If {@code r == 32}, this is equivalent to calling {@code write(x)}
     * and any {@code int} value is permitted.
     *
     * @param  x the integer to write
     * @param  r the number of bits to write
     * @throws IllegalArgumentException unless {@code 1 <= r <= 32}
     * @throws IllegalArgumentException if {@code r < 32} and {@code x}
     *         is outside the range 0 to 2<sup><em>r</em></sup> &minus; 1, inclusive
     */
    public static void write(int x, int r) {
        if (r == 32) {
            write(x);
            return;
        }
        if (r < 1 || r > 32)         throw new IllegalArgumentException("Illegal value for r = " + r);
        if (x < 0 || x >= (1L << r)) throw new IllegalArgumentException("Illegal " + r + "-bit int = " + x);
        for (int i = 0; i < r; i++) {
            boolean bit = ((x >>> (r - i - 1)) & 1) == 1;
            writeBit(bit);
        }
    }





   /**
     * Writes the 64-bit double to standard output.
     * @param x the {@code double} to write.
     */
    public static void write(double x) {
        write(Double.doubleToRawLongBits(x));
    }

   /**
     * Writes the 64-bit long to standard output.
     * @param x the {@code long} to write.
     */
    public static void write(long x) {
        writeByte((int) ((x >>> 56) & 0xff));
        writeByte((int) ((x >>> 48) & 0xff));
        writeByte((int) ((x >>> 40) & 0xff));
        writeByte((int) ((x >>> 32) & 0xff));
        writeByte((int) ((x >>> 24) & 0xff));
        writeByte((int) ((x >>> 16) & 0xff));
        writeByte((int) ((x >>>  8) & 0xff));
        writeByte((int) ((x >>>  0) & 0xff));
    }

   /**
     * Writes the 32-bit float to standard output.
     * @param x the {@code float} to write.
     */
    public static void write(float x) {
        write(Float.floatToRawIntBits(x));
    }

   /**
     * Writes the 16-bit short to standard output.
     * @param x the {@code short} to write
     */
    public static void write(short x) {
        writeByte((x >>>  8) & 0xff);
        writeByte((x >>>  0) & 0xff);
    }

   /**
     * Writes the 8-bit char to standard output.
     * @param x the {@code char} to write.
     * @throws IllegalArgumentException if {@code x} is not between 0 and 255.
     */
    public static void write(char x) {
        if (x < 0 || x >= 256) throw new IllegalArgumentException("Illegal 8-bit char = " + x);
        writeByte(x);
    }

   /**
     * Writes the <em>r</em>-bit char to standard output.
     * @param x the {@code char} to write.
     * @param r the number of relevant bits in the char.
     * @throws IllegalArgumentException if {@code r} is not between 1 and 16.
     * @throws IllegalArgumentException if {@code x} is not between 0 and 2<sup>r</sup> - 1.
     */
    public static void write(char x, int r) {
        if (r == 8) {
            write(x);
            return;
        }
        if (r < 1 || r > 16) throw new IllegalArgumentException("Illegal value for r = " + r);
        if (x >= (1 << r))   throw new IllegalArgumentException("Illegal " + r + "-bit char = " + x);
        for (int i = 0; i < r; i++) {
            boolean bit = ((x >>> (r - i - 1)) & 1) == 1;
            writeBit(bit);
        }
    }

   /**
     * Writes the string of 8-bit characters to the standard output.
     * If any character is invalid, no bits are written.
     *
     * @param  s the {@code String} to write
     * @throws IllegalArgumentException if any character in the string is not
     *         between 0 and 255
     */
    public static void write(String s) {
        write(s, 8);
    }

   /**
     * Writes the string of <em>r</em>-bit characters to standard output.
     * If any character is invalid, no bits are written.
     *
     * @param  s the {@code String} to write
     * @param  r the number of relevant bits in each character
     * @throws IllegalArgumentException unless {@code r} is between 1 and 16
     * @throws IllegalArgumentException if any character in the string is not
     *         between 0 and 2<sup>r</sup> - 1
     */
    public static void write(String s, int r) {
        ensureOpen();

        if (r < 1 || r > 16) {
            throw new IllegalArgumentException("Illegal value for r = " + r);
        }

        // validate all characters before writing any bits
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) >= (1 << r)) {
                throw new IllegalArgumentException("Illegal " + r + "-bit char = " + s.charAt(i));
            }
        }

        for (int i = 0; i < s.length(); i++)
            write(s.charAt(i), r);
    }

    /**
     * Reads a nonnegative integer n as a command-line argument and
     * writes the integers 0 through n-1 as 32-bit integers to standard output.
     *
     * @param args the command-line arguments
     * @throws IllegalArgumentException unless exactly one nonnegative integer is specified
     */
    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Usage: java BinaryStdOut n");
        }
        int n = Integer.parseInt(args[0]);
        if (n < 0) throw new IllegalArgumentException("n must be nonnegative");

        for (int i = 0; i < n; i++) {
            BinaryStdOut.write(i);
        }
        BinaryStdOut.flush();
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
