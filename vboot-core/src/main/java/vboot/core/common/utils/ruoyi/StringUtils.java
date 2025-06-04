package vboot.core.common.utils.ruoyi;

// Utilitário de strings
// String utility class
public class StringUtils {

    // Verifica se a string é nula ou vazia (após remover espaços)
    // Checks if string is null or empty after trimming
    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
