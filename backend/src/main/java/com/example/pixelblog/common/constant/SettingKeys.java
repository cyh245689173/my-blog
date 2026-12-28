package com.example.pixelblog.common.constant;

import java.util.List;
import java.util.Set;

/**
 * 站点设置白名单键（与 settings.setting_key 取值一致；API 与库中统一使用 camelCase）
 */
public final class SettingKeys {

    public static final String SITE_NAME = "siteName";
    public static final String SITE_SUBTITLE = "siteSubtitle";
    public static final String SITE_URL = "siteUrl";
    public static final String BACKGROUND_IMAGE = "backgroundImage";
    public static final String LOGIN_BACKGROUND = "loginBackground";
    public static final String ADMIN_BACKGROUND = "adminBackground";
    public static final String ADMIN_BACKGROUND_OPACITY = "adminBackgroundOpacity";
    public static final String SITE_BACKGROUND = "siteBackground";
    public static final String SITE_BACKGROUND_OPACITY = "siteBackgroundOpacity";
    public static final String DEFAULT_ARTICLE_COVER = "defaultArticleCover";
    public static final String AVATAR = "avatar";
    public static final String SITE_DESCRIPTION = "siteDescription";
    public static final String SITE_KEYWORDS = "siteKeywords";
    public static final String ICP = "icp";
    public static final String FOOTER_TEXT = "footerText";
    public static final String ABOUT_MD = "aboutMd";

    /** 全部白名单键（固定顺序，便于前端展示与返回） */
    public static final List<String> ALL_KEYS = List.of(
            SITE_NAME, SITE_SUBTITLE, SITE_URL, BACKGROUND_IMAGE, LOGIN_BACKGROUND,
            ADMIN_BACKGROUND, ADMIN_BACKGROUND_OPACITY, SITE_BACKGROUND, SITE_BACKGROUND_OPACITY,
            DEFAULT_ARTICLE_COVER, AVATAR,
            SITE_DESCRIPTION, SITE_KEYWORDS, ICP, FOOTER_TEXT, ABOUT_MD);

    private static final Set<String> ALLOWED = Set.copyOf(ALL_KEYS);

    private SettingKeys() {
    }

    public static boolean isAllowed(final String key) {
        return key != null && ALLOWED.contains(key);
    }
}
