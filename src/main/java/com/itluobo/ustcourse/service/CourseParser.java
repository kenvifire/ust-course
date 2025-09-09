package com.itluobo.ustcourse.service;

import com.itluobo.ustcourse.domain.Course;
import com.itluobo.ustcourse.domain.CourseSchedule;
import com.itluobo.ustcourse.domain.Section;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import javax.net.ssl.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.time.DayOfWeek;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CourseParser {

    // 日期时间格式化器


    private static SSLSocketFactory createSSLSocketFactory() throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext sslContext = SSLContext.getInstance("TLSv1.3");
        sslContext.init(null, new TrustManager[]{new X509TrustManager() {
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[0];
            }

            public void checkClientTrusted(X509Certificate[] certs, String authType) {
            }

            public void checkServerTrusted(X509Certificate[] certs, String authType) {
            }
        }}, new java.security.SecureRandom());
        return sslContext.getSocketFactory();
    }

    public static List<Course> parseCoursesFromUrl(String url) {
        try {

            URL obj = new URL(url);
            HttpsURLConnection con = (HttpsURLConnection) obj.openConnection();

            // Set TLS version explicitly
            con.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            con.setConnectTimeout(30000);
            con.setReadTimeout(30000);

            // Force TLSv1.2
            System.setProperty("https.protocols", "TLSv1.2");

            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            in.close();


            return parseCourses(Jsoup.parse(content.toString()));

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }


    public static List<Course> parseCoursesFromHtml(String html) {
        Document doc = Jsoup.parse(html);
        return parseCourses(doc);
    }

    public static List<Course> parseCourses(Document doc) {

        // 找到所有课程块
        Elements courseElements = doc.select("div.course");
        List<Course> courses = new ArrayList<>();

        for (Element courseElement : courseElements) {
            Course course = new Course();

            // 解析课程名称
            Element subjectElement = courseElement.selectFirst("div.subject");
            if (subjectElement != null) {
                course.setCourseName(subjectElement.text());
                String[] cnames = course.getCourseName().split(" ");
                course.setSubject(cnames[0]);
                course.setCourseId(cnames[1]);
            }
            // 解析课程属性
            Element attrElement = courseElement.selectFirst("span.crseattrword");
            if (attrElement != null) {
                course.setAttributes(attrElement.text());
            }

            // 解析课程描述
            Element descriptionElement = courseElement.selectFirst("tr:has(th:contains(DESCRIPTION)) td");
            if (descriptionElement != null) {
                course.setDescription(descriptionElement.text());
            }

            // 解析所有section
            Elements scheduleRows = courseElement.select("tr.secteven, tr.sectodd");
            List<Section> sections = new ArrayList<>();


            Section section = null;
            List<CourseSchedule> schedules = null;
            for (Element ele : scheduleRows) {

                // 解析Section名称
                Element sectionElement = ele.selectFirst("td:first-child");
                if (sectionElement != null && !sectionElement.text().trim().isEmpty()) {
                    section = new Section();
                    schedules = new ArrayList<>();
                    section.setCourseSchedule(schedules);
                    section.setSectionName(sectionElement.text());
                    sections.add(section);

                }


                // 解析配额信息
                Elements quotaElements = ele.select("td.numCol");
                if (quotaElements.size() >= 4) {
                    section.setQuota(quotaElements.get(0).text());
                    section.setEnrolled(quotaElements.get(1).text());
                    section.setAvailable(quotaElements.get(2).text());
                    section.setWaitlist(quotaElements.get(3).text());
                }

                CourseSchedule courseSchedule = new CourseSchedule();
                // 解析备注
                Element remarksElement = ele.selectFirst("td:last-child .classnotes .popupdetail");
                if (remarksElement != null) {
                    courseSchedule.setRemarks(remarksElement.text());
                }

                // 解析上课时间C
                Element timeElement = ele.selectFirst("td:nth-child(2)");

                if (timeElement != null) {
                    String timeText = timeElement.text();

                    // 解析时间字符串为具体的日期时间列表
                    parseCourseSchedule(timeText, courseSchedule);
                }


                // 解析上课地点
                Element locationElement = ele.selectFirst("td:nth-child(3)");
                if (locationElement != null) {
                    courseSchedule.setLocation(locationElement.text());
                }

                // 解析教师信息
                Element instructorElement = ele.selectFirst("td.instructor a");
                if (instructorElement != null) {
                    courseSchedule.setInstructor(instructorElement.text());
                }

                // 解析TA信息
                Element taElement = ele.selectFirst("td.instructor .taList a");
                if (taElement != null) {
                    courseSchedule.setTa(taElement.text());
                }
                schedules.add(courseSchedule);

            }

            course.setSections(sections);
            courses.add(course);
        }

        return courses;
    }


    public static void parseCourseSchedule(String timeText, CourseSchedule schedule) {

        timeText = timeText.trim();

        if (Character.isDigit(timeText.charAt(0))) {
            // 有日期范围的情况
            parseDateRange(timeText.substring(0, 25), schedule);
            parseWeeklySchedule(timeText.substring(26), schedule);
        } else {
            // 只有时间行的情况
            parseWeeklySchedule(timeText, schedule);
        }

    }

    private static void parseDateRange(String dateRange, CourseSchedule schedule) {
        try {
            String[] dateParts = dateRange.split(" - ");
            if (dateParts.length == 2) {
                schedule.setStartDate(dateParts[0].trim());
                schedule.setEndDate(dateParts[1].trim());
            }
        } catch (Exception e) {
            System.err.println("日期范围解析错误: " + dateRange);
        }
    }

    /**
     * 解析每周上课时间模式
     */
    private static void parseWeeklySchedule(String timePattern, CourseSchedule schedule) {
        try {
            // 使用正则表达式解析
            Pattern pattern = Pattern.compile("([A-Za-z]+)\\s+([0-9:]+(?:AM|PM))\\s+-\\s+([0-9:]+(?:AM|PM))");
            Matcher matcher = pattern.matcher(timePattern);

            if (matcher.find()) {
                String daysAbbr = matcher.group(1); // 星期缩写，如 "MoWeFr"
                String startTimeStr = matcher.group(2); // 开始时间，如 "02:00PM"
                String endTimeStr = matcher.group(3); // 结束时间，如 "05:50PM"
                schedule.setStartTime(startTimeStr);
                schedule.setEndTime(endTimeStr);

                // 解析星期几
                Set<DayOfWeek> daysOfWeek = parseDaysOfWeek(daysAbbr);

                // 创建每周上课时间对象
                for (DayOfWeek day : daysOfWeek) {
                    schedule.addWeekDay(day);
                }
            }
        } catch (Exception e) {
            System.err.println("时间模式解析错误: " + timePattern);
        }
    }

    /**
     * 解析星期几的缩写
     */
    private static Set<DayOfWeek> parseDaysOfWeek(String daysAbbr) {
        Set<DayOfWeek> days = new HashSet<>();
        Map<String, DayOfWeek> dayMap = new HashMap<>();

        dayMap.put("Mo", DayOfWeek.MONDAY);
        dayMap.put("Tu", DayOfWeek.TUESDAY);
        dayMap.put("We", DayOfWeek.WEDNESDAY);
        dayMap.put("Th", DayOfWeek.THURSDAY);
        dayMap.put("Fr", DayOfWeek.FRIDAY);
        dayMap.put("Sa", DayOfWeek.SATURDAY);
        dayMap.put("Su", DayOfWeek.SUNDAY);

        // 解析缩写字符串，每两个字符代表一个星期几
        for (int i = 0; i < daysAbbr.length(); i += 2) {
            if (i + 2 <= daysAbbr.length()) {
                String abbr = daysAbbr.substring(i, i + 2);
                DayOfWeek day = dayMap.get(abbr);
                if (day != null) {
                    days.add(day);
                }
            }
        }

        return days;
    }

}