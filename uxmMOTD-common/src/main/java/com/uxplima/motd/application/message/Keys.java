package com.uxplima.motd.application.message;

import com.uxplima.uxmlib.text.message.MessageKey;

public enum Keys implements MessageKey {
    USAGE("admin.usage", "<tag:'MOTD'> <body>Add <value>help<body> after this command to see everything it does."),
    VERSION("admin.version", "<tag:'MOTD'> <body>uxmMOTD <value><version>"),
    RELOADED("admin.reloaded", "<tag:'MOTD'> <body>The configuration is loaded again, in <value><ms><body> ms."),
    RELOAD_FAILED("admin.reload-failed", "<etag:'ERROR'> <body>The reload failed. The console holds the reason."),

    MAINTENANCE_TURNED_ON(
            "maintenance.turned-on", "<tag:'MOTD'> <warn>Maintenance is on. The server list says so now."),
    MAINTENANCE_TURNED_OFF(
            "maintenance.turned-off", "<tag:'MOTD'> <good>Maintenance is off. The server is open again."),
    MAINTENANCE_ALREADY_ON("maintenance.already-on", "<tag:'MOTD'> <body>Maintenance was already on. Nothing changed."),
    MAINTENANCE_ALREADY_OFF(
            "maintenance.already-off", "<tag:'MOTD'> <body>Maintenance was already off. Nothing changed."),
    MAINTENANCE_STATUS_ON("maintenance.status-on", "<tag:'MOTD'> <warn>Maintenance is on."),
    MAINTENANCE_STATUS_OFF("maintenance.status-off", "<tag:'MOTD'> <good>Maintenance is off."),
    MAINTENANCE_KICK(
            "maintenance.kick",
            "<h:'Maintenance'><newline><newline><subtext>The server is closed for a short time.<newline><subtext>Please come back soon."),

    COMMAND_NO_PERMISSION("command.no-permission", "<etag:'ERROR'> <body>You do not have permission to do that."),

    COMMAND_PLAYER_ONLY("command.player-only", "<etag:'ERROR'> <body>Only a player can run this command."),
    COMMAND_INVALID_VALUE(
            "command.invalid-value",
            "<etag:'ERROR'> <body><value><input><body> is not a valid <value><argument><body>."),
    COMMAND_INVALID_VALUE_WHY(
            "command.invalid-value-why",
            "<etag:'ERROR'> <body><value><input><body> is not a valid <value><argument><body>: <subtext><reason>"),
    COMMAND_NOT_ONE_OF(
            "command.not-one-of",
            "<etag:'ERROR'> <body><value><input><body> is not a valid <value><argument><body>. Try one of <value><allowed><body>."),
    COMMAND_INVALID_ARGUMENT("command.invalid-argument", "<etag:'ERROR'> <body><detail>"),
    COMMAND_BAD_ARGUMENT("command.bad-argument", "<etag:'ERROR'> <body>That argument is not valid."),
    COMMAND_INTERNAL_ERROR(
            "command.internal-error",
            "<etag:'ERROR'> <body>Something went wrong while running this command. The console holds the reason."),
    COMMAND_ON_COOLDOWN(
            "command.on-cooldown", "<etag:'ERROR'> <body>Wait <value><time><body> before you use this again."),
    COMMAND_USAGE_HEADER("command.usage-header", "<h:'Usage'>"),
    COMMAND_HELP_HEADER(
            "command.help-header", "<h:'Help'> <dim>/<value><command> <dim>(<value><page><dim>/<value><pages><dim>)"),
    COMMAND_HELP_ENTRY("command.help-entry", "<value>/<command><dim><arguments> • <subtext><description>"),
    COMMAND_HELP_ENTRY_BARE("command.help-entry-bare", "<value>/<command><dim><arguments>"),
    COMMAND_HELP_FILL_HINT("command.help-fill-hint", "<subtext>Click to write this command."),
    COMMAND_HELP_PAGE_HINT("command.help-page-hint", "<subtext>Page <value><page>"),

    DOCTOR_HEADER("admin.doctor.header", "<h:'How this plugin is'>"),
    DOCTOR_OK("admin.doctor.ok", "<good>ok<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WARN("admin.doctor.warn", "<warn>warn<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_FAIL("admin.doctor.fail", "<bad>fail<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WELL("admin.doctor.well", "<tag:'MOTD'> <body>Everything answered."),
    DOCTOR_UNWELL(
            "admin.doctor.unwell",
            "<etag:'ERROR'> <body>Something is wrong above. The console carries the whole of it."),
    DOCTOR_CHECK_CONTENT("admin.doctor.check.content", "content"),
    DOCTOR_CHECK_ICONS("admin.doctor.check.icons", "server icons"),
    DOCTOR_CONTENT_NONE("admin.doctor.content.none", "no MOTD was read, so the server list shows nothing of ours"),
    DOCTOR_CONTENT_READ("admin.doctor.content.read", "<count> read"),
    DOCTOR_ICONS_NONE("admin.doctor.icons.none", "none set, so the server list shows the server's own icon"),
    DOCTOR_ICONS_UNREADABLE(
            "admin.doctor.icons.unreadable",
            "none of the <wanted> icons could be read; an icon must be a 64 by 64 PNG"),
    DOCTOR_ICONS_READ("admin.doctor.icons.read", "<loaded> read"),
    DOCTOR_ICONS_SOME("admin.doctor.icons.some", "<loaded> of <wanted> read; the others show the server's own icon");
    public static final String DOCTOR_CHECKS = "admin.doctor.check";

    private final String path;
    private final String defaultTemplate;

    Keys(String path, String defaultTemplate) {
        this.path = path;
        this.defaultTemplate = defaultTemplate;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String defaultTemplate() {
        return defaultTemplate;
    }
}
