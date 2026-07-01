import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;

public class Generate {
    public static void main(String[] args) throws Exception {
        Map<String, String[]> categories = new HashMap<>();
        categories.put("Christmas", new String[]{"last_christmas", "jingle_bell_rock", "beginning_to_look", "all_i_want", "we_wish_you"});
        categories.put("Fun", new String[]{"morning_joy", "sweet_alarm", "happy_whistle", "cartoon_bounce", "sunny_day"});
        categories.put("Religious", new String[]{"temple_bell", "om_chant", "tibetan_bowls", "morning_prayer", "zen_garden"});
        categories.put("Nature", new String[]{"birds_singing", "ocean_waves", "raindrops", "crickets", "jungle_morning"});
        categories.put("Sci_Fi", new String[]{"spaceship_alarm", "laser_blaster", "alien_transmission", "warp_drive", "robot_beeps"});
        categories.put("Relaxing", new String[]{"slow_morning", "lo_fi_chill", "soft_piano", "acoustic_sunrise", "ambient_pad"});
        categories.put("Loud", new String[]{"air_horn", "fire_alarm", "siren", "extreme_buzzer", "heavy_metal"});
        categories.put("Electronic", new String[]{"techno_beat", "synthwave", "dubstep_drop", "cyber_glitch", "8_bit_retro"});
        categories.put("Classic_Clocks", new String[]{"grandfather_clock", "digital_beep", "vintage_bell", "pocket_watch", "cuckoo_clock"});
        categories.put("Animals", new String[]{"rooster_crow", "dog_bark", "cat_meow", "lion_roar", "wolf_howl"});

        int sampleRate = 22050;
        double durationSecs = 1.5;
        int numSamples = (int) (sampleRate * durationSecs);

        File outDir = new File("app/src/main/res/raw");
        if (!outDir.exists()) outDir.mkdirs();

        for (Map.Entry<String, String[]> entry : categories.entrySet()) {
            for (String f : entry.getValue()) {
                long seed = Math.abs(f.hashCode());
                java.util.Random random = new java.util.Random(seed);

                double freqBase = 200.0 + random.nextDouble() * 800.0;
                double modulation = random.nextDouble() * 5.0;
                double decay = 0.5 + random.nextDouble() * 3.5;

                File file = new File(outDir, f + ".wav");
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    int byteRate = sampleRate * 2;
                    int dataSize = numSamples * 2;
                    ByteBuffer header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
                    header.put("RIFF".getBytes());
                    header.putInt(36 + dataSize);
                    header.put("WAVE".getBytes());
                    header.put("fmt ".getBytes());
                    header.putInt(16);
                    header.putShort((short) 1);
                    header.putShort((short) 1);
                    header.putInt(sampleRate);
                    header.putInt(byteRate);
                    header.putShort((short) 2);
                    header.putShort((short) 16);
                    header.put("data".getBytes());
                    header.putInt(dataSize);
                    fos.write(header.array());

                    ByteBuffer audioData = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN);
                    for (int i = 0; i < numSamples; i++) {
                        double t = (double) i / sampleRate;
                        double v = Math.sin(2 * Math.PI * freqBase * t + modulation * Math.sin(2 * Math.PI * 10 * t));
                        double env = Math.exp(-t * decay);
                        int sample = (int) (v * env * 32767.0 * 0.8);
                        if (sample > 32767) sample = 32767;
                        if (sample < -32768) sample = -32768;
                        audioData.putShort((short) sample);
                    }
                    fos.write(audioData.array());
                }
            }
        }
        System.out.println("Generated 50 WAV files in " + outDir.getAbsolutePath());
    }
}
