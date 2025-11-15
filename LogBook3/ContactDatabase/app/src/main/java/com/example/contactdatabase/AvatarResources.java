package com.example.contactdatabase;

public class AvatarResources {
    public static final int[] AVATARS = {
            R.drawable.avatar_1,
            R.drawable.avatar_2,
            R.drawable.avatar_3,
            R.drawable.avatar_4,
            R.drawable.avatar_5,
            R.drawable.avatar_6,
            R.drawable.avatar_7,
            R.drawable.avatar_8
    };

    public static int getDefaultAvatar() {
        return AVATARS[0];
    }
    public static String[] getAvatarNames() {
        String[] names = new String[AVATARS.length];
        for (int i = 0; i < AVATARS.length; i++) {
            names[i] = "Avatar " + (i + 1);
        }
        return names;
    }
}