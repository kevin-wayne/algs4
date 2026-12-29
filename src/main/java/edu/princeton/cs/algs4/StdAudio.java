/******************************************************************************
 *  Compilation:  javac StdAudio.java
 *  Execution:    java StdAudio
 *  Dependencies: none
 *
 *  Simple library for reading, writing, and manipulating audio.
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

import javax.sound.sampled.Clip;

import java.io.File;
import java.io.ByteArrayInputStream;
import java.io.IOException;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

import java.util.LinkedList;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 *  The {@code StdAudio} class provides static methods for
 *  playing, reading, and saving audio.
 *  It uses a simple audio model that allows you
 *  to send one sample to the sound card at a time.
 *  Each sample is a real number between –1.0 and +1.0.
 *  The samples are played in real time using a sampling
 *  rate of 44,100 Hz.
 *  In addition to playing individual samples, standard audio supports
 *  reading, writing, and playing audio files in a variety of standard formats.
 *  <p>
 *  See {@link StdAudioStereo} for a version that supports
 *  <em>stereo</em> audio (separate left and right channels).
 *  <p>
 *  <b>Getting started.</b>
 *  To use this class, you must have {@code StdAudio} in your Java classpath.
 *  Here are three possible ways to do this:
 *  <ul>
 *  <li> If you ran our autoinstaller, use the commands
 *  {@code javac-introcs} and {@code java-introcs} (or {@code javac-algs4}
 *  and {@code java-algs4}) when compiling and executing. These commands
 *  add {@code stdlib.jar} (or {@code algs4.jar}) to the Java classpath, which
 *  provides access to {@code StdAudio}.
 *  <li> Download <a href = "https://introcs.cs.princeton.edu/java/code/stdlib.jar">stdlib.jar</a>
 *  (or <a href = "https://algs4.cs.princeton.edu/code/algs4.jar">algs4.jar</a>)
 *  and add it to the Java classpath.
 *  <li> Download <a href = "https://introcs.cs.princeton.edu/java/stdlib/StdAudio.java">StdAudio.java</a>
 *  and put it in the working directory.
 *  </ul>
 *  <p>
 *  As a test, cut-and-paste the following short program into your editor:
 *  <pre>
 *   public class TestStdAudio {
 *       public static void main(String[] args) {
 *           double freq = 440.0;
 *           for (int i = 0; i &lt; StdAudio.SAMPLE_RATE; i++) {
 *               double sample = 0.5 * Math.sin(2 * Math.PI * freq * i / StdAudio.SAMPLE_RATE);
 *               StdAudio.play(sample);
 *           }
 *           StdAudio.drain();
 *       }
 *   }
 *  </pre>
 *  <p>
 *  If you are using {@code algs4.jar}, include the following
 *  import statement at the beginning of your program:
 *  <pre>
 *  import edu.princeton.cs.algs4.StdAudio;
 *  </pre>
 *  <p>
 *  If you compile and execute the program, you should hear a pure tone
 *  whose frequency is concert A (440 Hz).
 *
 *  <p>
 *  <b>Playing audio samples.</b>
 *  You can use the following two methods to play individual audio samples:
 *  <ul>
 *  <li> {@link #play(double sample)}
 *  <li> {@link #play(double[] samples)}
 *  </ul>
 *  <p>
 *  Each method sends the specified sample (or samples) to the sound card.
 *  The individual samples are real numbers between –1.0 and +1.0. If a
 *  sample is outside this range, it will be <em>clipped</em> (rounded to
 *  –1.0 or +1.0). The samples are played in real time using a sampling
 *  rate of 44,100 Hz.
 *
 *  <p>
 *  <b>Playing audio files.</b>
 *  You can use the following method to play an audio file:
 *  <ul>
 *  <li> {@link #play(String filename)}
 *  </ul>
 *  <p>
 *  It plays an audio file (in WAVE, AU, AIFF, or MIDI format) and does
 *  not return until the audio file is finished playing. This can produce
 *  particularly striking programs with minimal code.
 *  For example, the following code fragment plays a drum loop:
 *
 *  <pre>
 *   while (true) {
 *       StdAudio.play("BassDrum.wav");
 *       StdAudio.play("SnareDrum.wav");
 *   }
 *  </pre>
 *
 *  The individual audio files
 *  (such as <a href = "https://introcs.cs.princeton.edu/java/stdlib/BassDrum.wav">BassDrum.wav</a>
 *  and <a href = "https://introcs.cs.princeton.edu/java/stdlib/SnareDrum.wav">SnareDrum.wav</a>)
 *  must be accessible to Java, typically
 *  by being in the same directory as the {@code .class} file.
 *  <p>
 *
 *  <b>Reading and writing audio files.</b>
 *  You can read and write audio files using the following two methods:
 *  <ul>
 *  <li> {@link #read(String filename)}
 *  <li> {@link #save(String filename, double[] samples)}
 *  </ul>
 *  <p>
 *  The {@code read()} method returns an array of monaural samples
 *  with values between –1.0 and +1.0.
 *  The {@code save()} method writes one channel per sample array.
 *
 *  <p>
 *  <b>Audio file formats.</b>
 *  This class uses the Java Sound API to read, write, and play audio files.
 *  The formats available for reading and playback depend on the system
 *  and typically include WAVE, AU, AIFF, and MIDI.
 *  <p>
 *  An <em>audio data format</em> specifies
 *  <ul>
 *  <li> the sampling rate (e.g., 44,100 Hz)
 *  <li> the number of bits per sample per channel (e.g., 8 or 16)
 *  <li> the number of channels (e.g., one for monaural or two for stereo)
 *  <li> the byte order (little-endian or big-endian)
 *  <li> the encoding scheme (e.g., linear PCM)
 *  </ul>
 *  <p>
 *  When reading files, this class converts the audio to 16-bit signed
 *  linear PCM at 44,100 Hz before returning the samples as doubles.
 *  When saving files, it uses the same sampling rate and encoding.
 *  The byte order is little-endian for WAVE and big-endian for AU and AIFF.
 *
 *  <p>
 *  <b>Recording audio.</b>
 *  The following methods record audio played by {@link #play(double)},
 *  {@link #play(double[])}, or {@link #play(String)}.
 *  <ul>
 *  <li> {@link #startRecording()}
 *  <li> {@link #stopRecording()}
 *  </ul>
 *  <p>
 *  The method {@code startRecording()} begins recording audio.
 *  The method {@code stopRecording()} stops recording and returns the recorded
 *  samples as an array of doubles.
 *  <p>
 *  When recording, {@link #play(String)} reads the audio file more than once.
 *  The audio file must remain unchanged during playback.
 *  <p>
 *  Audio played by {@link #playInBackground(String)} is not recorded.
 *  <p>
 *  For thread safety, calls to {@link #startRecording()} and
 *  {@link #stopRecording()} must not overlap each other or any
 *  call to a {@code play()} method. The simplest way to ensure this
 *  is to make these calls from the same thread.
 *  <p>
 *  <b>Playing audio files in a background thread.</b>
 *  You can use the following methods to play an audio file in a background thread
 *  (e.g., as a background score in your program).
 *  <ul>
 *  <li> {@link #playInBackground(String filename)}
 *  <li> {@link #stopInBackground()}
 *  </ul>
 *  <p>
 *  Each call to {@link #playInBackground(String)} starts a separate
 *  thread and returns without waiting for the file to finish playing.
 *  You can play multiple files simultaneously.
 *  To wait for a file to finish playing, use {@link #play(String)}.
 *  To stop background playback, use {@link #stopInBackground()}.
 *  <p>
 *  If called from the main thread, background playback continues
 *  after {@code main()} returns and prevents the Java virtual machine
 *  from terminating normally until playback finishes.
 *  <p>
 *  <b>Draining standard audio.</b>
 *  The {@code play()} methods that take individual samples or arrays
 *  of samples use an internal buffer. They can return before all
 *  samples have been sent to the sound card.
 *  <p>
 *  During normal shutdown of the Java virtual machine, the library
 *  automatically calls {@link #drain()} if the audio output line is open.
 *  You can usually omit the call to {@code drain()} at the end of
 *  {@code main()}. Call {@code drain()} explicitly if you want to wait
 *  for the buffered samples to play before continuing.
 *  <p>
 *  If the audio output line does not accept all buffered samples,
 *  the method that tried to send them throws an {@link IllegalStateException}.
 *  Any unsent samples in that buffer are discarded.
 *  <p>
 *  <b>Reference.</b>
 *  For additional documentation,
 *  see <a href="https://introcs.cs.princeton.edu/15inout">Section 1.5</a> of
 *  <em>Computer Science: An Interdisciplinary Approach</em>
 *  by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public final class StdAudio {

    /**
     *  The sample rate: 44,100 Hz for CD quality audio.
     */
    public static final int SAMPLE_RATE = 44100;

    private static final int BYTES_PER_SAMPLE = 2;       // 16-bit audio
    private static final int BITS_PER_SAMPLE = 16;       // 16-bit audio
    private static final int MAX_16_BIT = 32768;
    private static final int SAMPLE_BUFFER_SIZE = 4096;

    private static final int MONAURAL = 1;
    private static final int STEREO = 2;
    private static final boolean LITTLE_ENDIAN = false;
    private static final boolean BIG_ENDIAN    = true;
    private static final boolean SIGNED        = true;
    private static final boolean UNSIGNED      = false;


    private static volatile SourceDataLine line;  // to play the sound
    private static byte[] buffer;                 // our internal buffer
    private static int bufferSize = 0;            // number of bytes currently in internal buffer

    // queue of background Runnable objects
    private static LinkedList<BackgroundRunnable> backgroundRunnables = new LinkedList<>();

    // for recording audio
    private static QueueOfDoubles recordedSamples = null;
    private static boolean isRecording = false;

    // Finish playing buffered samples when the JVM shuts down.
    static {
        Thread hook = new Thread(() -> {
            if (line == null) return;
            drain();

            // On some systems, audio may still be playing after
            // drain() returns. Allow time for playback to finish.
            try {
                Thread.sleep(100);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        try {
            Runtime.getRuntime().addShutdownHook(hook);
        }
        catch (IllegalStateException e) {
            // The JVM is already shutting down.
        }
    }

    private StdAudio() {
        // can not instantiate
    }

    // open the audio output line on the first call to play a sample
    private static synchronized void init() {
        if (line != null) return;
        SourceDataLine output = null;
        try {
            // 44,100 Hz, 16-bit audio, monaural, signed PCM, little endian
            AudioFormat format = new AudioFormat((float) SAMPLE_RATE, BITS_PER_SAMPLE, MONAURAL, SIGNED, LITTLE_ENDIAN);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);

            output = (SourceDataLine) AudioSystem.getLine(info);
            output.open(format, SAMPLE_BUFFER_SIZE * BYTES_PER_SAMPLE);

            // the internal buffer is a fraction of the actual buffer size, this choice is arbitrary
            // it gets divided because we can't expect the buffered data to line up exactly with when
            // the sound card decides to push out its samples.
            buffer = new byte[SAMPLE_BUFFER_SIZE * BYTES_PER_SAMPLE/3];

            output.start();
            line = output;
        }
        catch (LineUnavailableException | IllegalArgumentException e) {
            if (output != null) output.close();
            throw new IllegalStateException("could not open audio output line", e);
        }
    }

    // get an AudioInputStream object from a file
    private static AudioInputStream getAudioInputStreamFromFile(String filename) {
        if (filename == null) {
            throw new IllegalArgumentException("filename is null");
        }

        try {
            // first try to read file from local file system
            File file = new File(filename);
            if (file.exists()) {
                return AudioSystem.getAudioInputStream(file);
            }

            // look for the resource relative to the class, then at the classpath root
            URL resource = StdAudio.class.getResource(filename);
            if (resource == null) {
                resource = StdAudio.class.getClassLoader().getResource(filename);
            }
            if (resource != null) {
                return AudioSystem.getAudioInputStream(resource);
            }

            // try the filename as a URL (including a jar URL)
            URI uri = new URI(filename);
            if (uri.isAbsolute()) {
                URL url = uri.toURL();
                return AudioSystem.getAudioInputStream(url);
            }
            else throw new IllegalArgumentException("could not read audio file '" + filename + "'");
        }
        catch (IOException | URISyntaxException e) {
            throw new IllegalArgumentException("could not read audio file '" + filename + "'", e);
        }
        catch (UnsupportedAudioFileException e) {
            throw new IllegalArgumentException("file of unsupported audio file format: '" + filename + "'", e);
        }
    }

    // Discard the block on failure because some samples may have played.
    private static void writeBuffer() {
        int count = bufferSize;
        bufferSize = 0;
        try {
            if (line.write(buffer, 0, count) != count) {
                throw new IllegalStateException("incomplete audio write");
            }
        }
        catch (RuntimeException e) {
            // Open a new line the next time a sample is played.
            SourceDataLine failedLine = line;
            line = null;
            failedLine.close();
            throw e;
        }
    }

    /**
     * Sends any buffered samples to the sound card and waits for the
     * audio output line to drain. This method does nothing if the line
     * has not been opened. This method does not wait for audio files
     * started by {@link #playInBackground(String)} to finish playing.
     *
     * @throws IllegalStateException if the audio output line does not
     *         accept all buffered samples
     */
    public static synchronized void drain() {
        if (line == null) return;
        if (bufferSize > 0) writeBuffer();
        line.drain();
    }

    /**
     * Closes standard audio.
     */
/*
    public static void close() {
        drain();
        line.stop();
    }
*/
    /**
     * Writes one sample (between –1.0 and +1.0) to standard audio.
     * If the sample is outside the range, it will be clipped
     * (rounded to –1.0 or +1.0).
     *
     * @param  sample the sample to play
     * @throws IllegalArgumentException if the sample is {@code Double.NaN}
     * @throws IllegalStateException if the audio output line cannot be opened
     *         or does not accept all buffered samples
     */
    public static synchronized void play(double sample) {
        if (Double.isNaN(sample)) throw new IllegalArgumentException("sample is NaN");

        if (line == null) init();

        // clip if outside [-1, +1]
        if (sample < -1.0) sample = -1.0;
        if (sample > +1.0) sample = +1.0;

        // save sample if recording
        if (isRecording) {
            recordedSamples.enqueue(sample);
        }

        // convert to bytes
        short s = (short) (MAX_16_BIT * sample);
        if (sample == 1.0) s = Short.MAX_VALUE;   // special case since 32768 not a short
        buffer[bufferSize++] = (byte) s;
        buffer[bufferSize++] = (byte) (s >> 8);   // little endian

        // send to sound card if buffer is full
        if (bufferSize == buffer.length) writeBuffer();
    }

    /**
     * Writes the array of samples (between –1.0 and +1.0) to standard audio.
     * If a sample is outside the range, it will be clipped.
     *
     * @param  samples the array of samples to play
     * @throws IllegalArgumentException if any sample is {@code Double.NaN}
     * @throws IllegalArgumentException if {@code samples} is {@code null}
     * @throws IllegalStateException if the audio output line cannot be opened
     *         or does not accept all buffered samples
     */
    public static void play(double[] samples) {
        if (samples == null) throw new IllegalArgumentException("argument to play() is null");

        for (int i = 0; i < samples.length; i++) {
            if (Double.isNaN(samples[i])) throw new IllegalArgumentException("sample is NaN");
        }

        for (int i = 0; i < samples.length; i++) {
            play(samples[i]);
        }
    }

    /**
     * Plays an audio file (in WAVE, AU, AIFF, or MIDI format) and waits
     * for it to finish.
     * <p>
     * When recording, this method reads the audio file more than once.
     * The audio file must remain unchanged during playback.
     * Do not start or stop a recording from another thread
     * while the audio file is playing.
     *
     * @param filename the name of the audio file
     * @throws IllegalArgumentException if unable to play {@code filename}
     * @throws IllegalArgumentException if {@code filename} is {@code null}
     * @throws IllegalStateException if the audio output line does not
     *         accept all samples buffered before this call
     */
    public static void play(String filename) {

        double[] recording = null;
        if (isRecording) recording = read(filename);

        SourceDataLine line = null;
        int BUFFER_SIZE = 4096; // 4K buffer
        try (AudioInputStream ais = getAudioInputStreamFromFile(filename)) {
            AudioFormat audioFormat = ais.getFormat();
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, audioFormat);
            line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(audioFormat);
            drain();                 // finish earlier samples before playing the file
            line.start();
            byte[] samples = new byte[BUFFER_SIZE];
            int count;
            while ((count = ais.read(samples, 0, BUFFER_SIZE)) != -1) {
                if (line.write(samples, 0, count) != count) {
                    throw new IOException("incomplete audio write");
                }
            }
            line.drain();
        }
        catch (IOException | LineUnavailableException e) {
            throw new IllegalArgumentException("could not play audio file '" + filename + "'", e);
        }
        finally {
            if (line != null) {
                line.close();
            }
        }

        // add samples to the recording only after successful playback
        if (recording != null) {
            synchronized (StdAudio.class) {
                for (double sample : recording)
                    recordedSamples.enqueue(sample);
            }
        }
    }


    /**
     * Reads the samples from an audio file (in WAVE, AU, AIFF, or MIDI format)
     * and returns them as an array of doubles with values between –1.0 and +1.0.
     * The audio is converted to 16-bit signed linear PCM at 44,100 Hz.
     * If the audio is stereo, it is converted to monaural.
     *
     * @param  filename the name of the audio file
     * @return the array of monaural samples
     * @throws IllegalArgumentException if {@code filename} is {@code null}
     * @throws IllegalArgumentException if the file cannot be read or
     *         the audio format or conversion is unsupported
     */
    public static double[] read(String filename) {
        // 4K buffer (must be a multiple of 2 for monaural or 4 for stereo)
        int READ_BUFFER_SIZE = 4096;

        // create AudioInputStream from file
        try (AudioInputStream fromAudioInputStream = getAudioInputStreamFromFile(filename)) {
            AudioFormat fromAudioFormat = fromAudioInputStream.getFormat();

            // normalize AudioInputStream to 44,100 Hz, 16-bit audio, monaural, signed PCM, little endian
            // https://docs.oracle.com/javase/tutorial/sound/converters.html
            AudioFormat toAudioFormat = new AudioFormat((float) SAMPLE_RATE, BITS_PER_SAMPLE, MONAURAL, SIGNED, LITTLE_ENDIAN);
            if (!AudioSystem.isConversionSupported(toAudioFormat, fromAudioFormat)) {
                throw new IllegalArgumentException("system cannot convert from " + fromAudioFormat + " to " + toAudioFormat);
            }

            // resampling an empty audio stream can add silent samples
            if (fromAudioInputStream.getFrameLength() == 0) return new double[0];

            // extract the audio data and convert to a double[] with each sample between -1 and +1
            try (AudioInputStream toAudioInputStream =
                         AudioSystem.getAudioInputStream(toAudioFormat, fromAudioInputStream)) {
                QueueOfDoubles queue = new QueueOfDoubles();
                byte[] bytes = new byte[READ_BUFFER_SIZE];
                int count;
                while ((count = toAudioInputStream.read(bytes, 0, READ_BUFFER_SIZE)) != -1) {

                    // little endian, monaural
                    for (int i = 0; i < count/2; i++) {
                        double sample = ((short) (((bytes[2*i+1] & 0xFF) << 8) | (bytes[2*i] & 0xFF))) / ((double) MAX_16_BIT);
                        queue.enqueue(sample);
                    }

                }
                return queue.toArray();
            }
        }
        catch (IOException ioe) {
            throw new IllegalArgumentException("could not read audio file '" + filename + "'", ioe);
        }
    }

    /**
     * Saves the samples as a monaural audio file in WAVE, AU, or AIFF format.
     * The file contains 16-bit signed linear PCM audio sampled at 44,100 Hz.
     * The filename extension must be {@code .wav}, {@code .au}, {@code .aif},
     * or {@code .aiff}, in all lowercase or all uppercase.
     * Samples outside the range {@code [-1.0, +1.0]} are clipped to the
     * nearest endpoint.
     *
     * @param  filename the name of the audio file
     * @param  samples the audio samples
     * @throws IllegalArgumentException if {@code filename} is {@code null} or empty
     * @throws IllegalArgumentException if {@code samples} is {@code null}
     * @throws IllegalArgumentException if any sample is {@code Double.NaN}
     * @throws IllegalArgumentException if the extension is unsupported
     *         or the file cannot be written
     */
    public static void save(String filename, double[] samples) {
        if (filename == null) {
            throw new IllegalArgumentException("filename is null");
        }
        if (samples == null) {
            throw new IllegalArgumentException("samples[] is null");
        }
        if (filename.length() == 0) {
            throw new IllegalArgumentException("argument to save() is the empty string");
        }

        // assumes 16-bit samples with sample rate = 44,100 Hz
        // use 16-bit audio, monaural, signed PCM, little Endian
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, MONAURAL, SIGNED, LITTLE_ENDIAN);
        byte[] data = new byte[2 * samples.length];
        for (int i = 0; i < samples.length; i++) {
            int temp = toPCM16(samples[i]);
            data[2*i + 0] = (byte) temp;
            data[2*i + 1] = (byte) (temp >> 8);   // little endian
        }


        // now save the file
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
            AudioInputStream ais = new AudioInputStream(bais, format, samples.length)) {

            if (filename.endsWith(".wav") || filename.endsWith(".WAV")) {
                if (!AudioSystem.isFileTypeSupported(AudioFileFormat.Type.WAVE, ais)) {
                    throw new IllegalArgumentException("saving to WAVE file format is not supported on this system");
                }
                AudioSystem.write(ais, AudioFileFormat.Type.WAVE, new File(filename));
            }
            else if (filename.endsWith(".au") || filename.endsWith(".AU")) {
                if (!AudioSystem.isFileTypeSupported(AudioFileFormat.Type.AU, ais)) {
                    throw new IllegalArgumentException("saving to AU file format is not supported on this system");
                }
                AudioSystem.write(ais, AudioFileFormat.Type.AU, new File(filename));
            }
            else if (filename.endsWith(".aif") || filename.endsWith(".aiff") || filename.endsWith(".AIF") || filename.endsWith(".AIFF")) {
                if (!AudioSystem.isFileTypeSupported(AudioFileFormat.Type.AIFF, ais)) {
                    throw new IllegalArgumentException("saving to AIFF file format is not supported on this system");
                }
                AudioSystem.write(ais, AudioFileFormat.Type.AIFF, new File(filename));
            }
            else {
                throw new IllegalArgumentException("file extension for saving must be .wav, .au, or .aif");
            }
        }
        catch (IOException ioe) {
            throw new IllegalArgumentException("unable to save file '" + filename + "'", ioe);
        }
    }

    // helper method to clamp samples before saving
    private static short toPCM16(double sample) {
        if (Double.isNaN(sample)) throw new IllegalArgumentException("sample is NaN");
        if (sample >=  1.0) return Short.MAX_VALUE;
        if (sample <= -1.0) return Short.MIN_VALUE;
        return (short) (sample * MAX_16_BIT);
    }

    /**
     * Stops background playback and discards samples still queued on each
     * background audio line. Samples already sent to the mixer may still play.
     * <p>
     * If a background thread is blocked while opening or reading
     * an audio file from a URL, it may continue to run until the
     * underlying I/O operation completes. This can prevent the
     * Java program from terminating.
     */
    public static synchronized void stopInBackground() {
        for (BackgroundRunnable runnable : backgroundRunnables) {
            runnable.stop();
        }
        backgroundRunnables.clear();
    }

    /**
     * Plays an audio file (in WAVE, AU, AIFF, or MIDI format) in its own
     * background thread. Multiple audio files can be played simultaneously.
     * <p>
     * Errors opening or playing the file are reported by the
     * background thread.
     *
     * @param filename the name of the audio file
     * @throws IllegalArgumentException if {@code filename} is {@code null}
     */
    public static synchronized void playInBackground(String filename) {
        BackgroundRunnable runnable = new BackgroundRunnable(filename);
        new Thread(runnable).start();
        backgroundRunnables.add(runnable);
    }

    private static class BackgroundRunnable implements Runnable {
        private volatile boolean exit = false;
        private final String filename;

        // accessed while holding the StdAudio.class lock
        private SourceDataLine activeLine;

        public BackgroundRunnable(String filename) {
            if (filename == null) {
                throw new IllegalArgumentException("filename is null");
            }
            this.filename = filename;
        }

        // https://www3.ntu.edu.sg/home/ehchua/programming/java/J8c_PlayingSound.html
        // play a wav or aif file
        // javax.sound.sampled.Clip fails for long clips (on some systems)
        public void run() {
            if (exit) return;

            SourceDataLine line = null;
            int BUFFER_SIZE = 4096; // 4K buffer

            try (AudioInputStream ais = getAudioInputStreamFromFile(filename)) {
                if (exit) return;

                AudioFormat audioFormat = ais.getFormat();
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, audioFormat);
                line = (SourceDataLine) AudioSystem.getLine(info);
                line.open(audioFormat);
                line.start();

                synchronized (StdAudio.class) {
                    if (exit) return;
                    activeLine = line;
                }

                byte[] samples = new byte[BUFFER_SIZE];
                while (!exit) {
                    int count = ais.read(samples, 0, BUFFER_SIZE);
                    if (exit || count == -1) break;
                    int written = line.write(samples, 0, count);
                    if (written != count && !exit) {
                        throw new IOException("incomplete audio write");
                    }
                }

                // finish playing queued samples only on normal completion
                if (!exit) line.drain();
            }
            catch (IOException | LineUnavailableException | IllegalArgumentException e) {
                System.err.println(e);
            }
            finally {
                synchronized (StdAudio.class) {
                    backgroundRunnables.remove(this);
                }
                if (line != null && line.isOpen()) line.close();
            }
        }

        // called by stopInBackground() while holding the StdAudio.class lock
        public void stop() {
            exit = true;
            if (activeLine != null) {
                activeLine.stop();
                activeLine.flush();
                activeLine.close();
            }
        }
    }


    /**
     * Loops an audio file (in WAVE, AU, AIFF, or MIDI format) in its
     * own background thread.
     *
     * @param filename the name of the audio file
     * @throws IllegalArgumentException if {@code filename} is {@code null}
     * @deprecated to be removed in a future update, as it doesn't interact
     *             well with {@link #playInBackground(String filename)} or
     *             {@link #stopInBackground()}.
     */
    @Deprecated
    public static synchronized void loopInBackground(String filename) {
        if (filename == null) throw new IllegalArgumentException();

        try (AudioInputStream ais = getAudioInputStreamFromFile(filename)) {
            Clip clip = AudioSystem.getClip();
            // Clip clip = (Clip) AudioSystem.getLine(new Line.Info(Clip.class));
            clip.open(ais);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
        catch (IOException | LineUnavailableException e) {
            System.err.println(e);
            return;
        }

        // keep JVM open
        new Thread(new Runnable() {
            public void run() {
                while (true) {
                    try {
                       Thread.sleep(1000);
                    }
                    catch (InterruptedException e) {
                        System.err.println(e);
                    }
                }
            }
        }).start();
    }


    /**
     * Turns on audio recording.
     * <p>
     * Do not call this method while another thread is executing
     * a {@code play()} method or {@link #stopRecording()}.
     *
     * @throws IllegalStateException if recording is already in progress
     */
    public static void startRecording() {
        if (!isRecording) {
            recordedSamples = new QueueOfDoubles();
            isRecording = true;
         }
         else {
             throw new IllegalStateException("startRecording() must not be called twice in a row");
         }
    }

    /**
     * Turns off audio recording and returns the recorded samples.
     * <p>
     * Do not call this method while another thread is executing
     * a {@code play()} method or {@link #startRecording()}.
     *
     * @return the array of recorded samples
     * @throws IllegalStateException if recording is not in progress
     */
    public static double[] stopRecording() {
        if (isRecording) {
            double[] results = recordedSamples.toArray();
            isRecording = false;
            recordedSamples = null;
            return results;
        }
        else {
            throw new IllegalStateException("stopRecording() must be called after calling startRecording()");
        }
    }


   /***************************************************************************
    * Helper class for reading and recording audio.
    ***************************************************************************/
    private static class QueueOfDoubles {
        private static final int INIT_CAPACITY = 16;
        private double[] a;   // array of doubles
        private int n;        // number of items in queue

        // create an empty queue
        public QueueOfDoubles() {
            a = new double[INIT_CAPACITY];
            n = 0;
        }

        // resize the underlying array holding the items
        private void resize(int capacity) {
            assert capacity >= n;
            double[] temp = new double[capacity];
            for (int i = 0; i < n; i++)
                temp[i] = a[i];
            a = temp;
        }

        // enqueue item onto the queue
        public void enqueue(double item) {
            if (n == a.length) resize(2*a.length);    // double length of array if necessary
            a[n++] = item;                            // add item
        }


        // number of items in queue
        public int size() {
            return n;
        }

        // return the items as an array of length n
        public double[] toArray() {
            double[] result = new double[n];
            for (int i = 0; i < n; i++)
                result[i] = a[i];
            return result;
        }

    }


    /**
     * Test client - plays some sound files and concert A.
     *
     * @param args the command-line arguments (none should be specified)
     */
    public static void main(String[] args) {
        // 440 Hz for 1 second
        double freq = 440.0;
        for (int i = 0; i < StdAudio.SAMPLE_RATE; i++) {
            StdAudio.play(0.5 * Math.sin(2*Math.PI * freq * i / StdAudio.SAMPLE_RATE));
        }


        String base = "https://introcs.cs.princeton.edu/java/stdlib/";

        // play some sound files
        StdAudio.play(base + "test.wav");          // helicopter
        StdAudio.play(base + "test-22050.wav");    // twenty-four
        StdAudio.play(base + "test.midi");         // a Mozart measure

        // a sound loop
        for (int i = 0; i < 10; i++) {
            StdAudio.play(base + "BassDrum.wav");
            StdAudio.play(base + "SnareDrum.wav");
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
