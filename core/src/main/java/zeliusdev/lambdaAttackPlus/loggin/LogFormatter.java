package zeliusdev.lambdaAttackPlus.loggin;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

public class LogFormatter extends Formatter {

  // displays the hour and am/pm
  private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter
      .ofPattern("HH:mm:ss")
      .withZone(ZoneId.systemDefault());

  @Override
  public String format(LogRecord record) {
    StringBuilder builder = new StringBuilder();

    builder.append(DATE_FORMAT.format(Instant.ofEpochMilli(record.getMillis()))).append(' ');
    builder.append(record.getLevel()).append(' ');
    builder.append('[').append(record.getLoggerName()).append(']').append(' ');
    builder.append(formatMessage(record));
    builder.append(System.lineSeparator());
    if (record.getThrown() != null) {
      StringWriter stackTrace = new StringWriter();
      record.getThrown().printStackTrace(new PrintWriter(stackTrace));
      builder.append(stackTrace);
    }
    return builder.toString();
  }
}
