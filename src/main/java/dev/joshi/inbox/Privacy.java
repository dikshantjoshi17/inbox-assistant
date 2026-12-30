package dev.joshi.inbox;

final class Privacy {
    static String clean(String text){
        if(text==null || text.isBlank() || text.length()>12000)
            throw new IllegalArgumentException("Use 1 to 12000 characters");
        return text.strip().replaceAll("(?i)[\\w.+-]+@[\\w.-]+\\.[a-z]{2,}","[email]")
            .replaceAll("(?<!\\w)\\+?\\d[\\d ().-]{6,}\\d(?!\\w)","[number]");
    }
}
