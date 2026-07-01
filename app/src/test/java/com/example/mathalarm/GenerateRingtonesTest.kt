package com.example.mathalarm

import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sin

class GenerateRingtonesTest {

    @Test
    fun generateRingtones() {
        val categories = mapOf(
            "Christmas" to listOf("last_christmas", "jingle_bell_rock", "beginning_to_look", "all_i_want", "we_wish_you"),
            "Fun" to listOf("morning_joy", "sweet_alarm", "happy_whistle", "cartoon_bounce", "sunny_day"),
            "Religious" to listOf("temple_bell", "om_chant", "tibetan_bowls", "morning_prayer", "zen_garden"),
            "Nature" to listOf("birds_singing", "ocean_waves", "raindrops", "crickets", "jungle_morning"),
            "Sci_Fi" to listOf("spaceship_alarm", "laser_blaster", "alien_transmission", "warp_drive", "robot_beeps"),
            "Relaxing" to listOf("slow_morning", "lo_fi_chill", "soft_piano", "acoustic_sunrise", "ambient_pad"),
            "Loud" to listOf("air_horn", "fire_alarm", "siren", "extreme_buzzer", "heavy_metal"),
            "Electronic" to listOf("techno_beat", "synthwave", "dubstep_drop", "cyber_glitch", "8_bit_retro"),
            "Classic_Clocks" to listOf("grandfather_clock", "digital_beep", "vintage_bell", "pocket_watch", "cuckoo_clock"),
            "Animals" to listOf("rooster_crow", "dog_bark", "cat_meow", "lion_roar", "wolf_howl")
        )

        val sampleRate = 22050
        val durationSecs = 1.5
        val numSamples = (sampleRate * durationSecs).toInt()

        val outDir = File("src/main/res/raw")
        if (!outDir.exists()) outDir.mkdirs()

        for ((_, files) in categories) {
            for (f in files) {
                val seed = Math.abs(f.hashCode())
                val random = java.util.Random(seed.toLong())

                val freqBase = 200.0 + random.nextDouble() * 800.0
                val modulation = random.nextDouble() * 5.0
                val decay = 0.5 + random.nextDouble() * 3.5

                val file = File(outDir, "$f.wav")
                FileOutputStream(file).use { fos ->
                    // Write WAV Header
                    val byteRate = sampleRate * 2
                    val dataSize = numSamples * 2
                    val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
                    header.put("RIFF".toByteArray())
                    header.putInt(36 + dataSize)
                    header.put("WAVE".toByteArray())
                    header.put("fmt ".toByteArray())
                    header.putInt(16) // Subchunk1Size
                    header.putShort(1) // AudioFormat (PCM)
                    header.putShort(1) // NumChannels
                    header.putInt(sampleRate)
                    header.putInt(byteRate)
                    header.putShort(2) // BlockAlign
                    header.putShort(16) // BitsPerSample
                    header.put("data".toByteArray())
                    header.putInt(dataSize)

                    fos.write(header.array())

                    // Write Audio Data
                    val audioData = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
                    for (i in 0 until numSamples) {
                        val t = i.toDouble() / sampleRate
                        val v = sin(2 * Math.PI * freqBase * t + modulation * sin(2 * Math.PI * 10 * t))
                        val env = Math.exp(-t * decay)
                        var sample = (v * env * 32767.0 * 0.8).toInt()
                        if (sample > 32767) sample = 32767
                        if (sample < -32768) sample = -32768
                        audioData.putShort(sample.toShort())
                    }
                    fos.write(audioData.array())
                }
            }
        }
        println("Generated 50 WAV files in ${outDir.absolutePath}")
    }
}
