package com.itluobo.ustcourse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itluobo.ustcourse.domain.*;
import com.itluobo.ustcourse.service.CalenderService;
import com.itluobo.ustcourse.service.UstCourseService;
import com.itluobo.ustcourse.vo.CalenderCreateReq;
import com.itluobo.ustcourse.vo.CalenderCreateResp;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.model.*;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.*;
import net.fortuna.ical4j.model.property.LocationType;
import net.fortuna.ical4j.model.property.immutable.ImmutableCalScale;
import net.fortuna.ical4j.model.property.immutable.ImmutableVersion;
import net.fortuna.ical4j.transform.recurrence.Frequency;
import net.fortuna.ical4j.util.RandomUidGenerator;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/calender/")
@CrossOrigin(origins = {"http://localhost:3000", "https://ust-calender.itluobo.com"})
public class CalenderController {


    List<String[]> courseList = new ArrayList<>();

    private List<Course> courses;

    private final ObjectMapper objectMapper;
    private RandomUidGenerator uidGenerator = new RandomUidGenerator();
    private final CalenderService calenderService;
    private final UstCourseService ustCourseService;


    private final String calenderId = "HKUST_MBA_BW_TEMP";
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH);
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mma", Locale.ENGLISH);

    public CalenderController(ObjectMapper objectMapper, CalenderService calenderService, UstCourseService ustCourseService) {
        this.objectMapper = objectMapper;
        this.calenderService = calenderService;
        this.ustCourseService = ustCourseService;


        courseList = new ArrayList<>();
        courseList.add(new String[]{"ECON 5110", "L3"});
        courseList.add(new String[]{"ISOM 5020", "L2"});
        courseList.add(new String[]{"MGMT 5590", "L2"});
        courseList.add(new String[]{"MGMT 5820", "L1"});
        loadCoursesFromJson();
    }

    private void loadCoursesFromJson() {
        try {
            ClassPathResource resource = new ClassPathResource("courses.json");
            if (resource.exists()) {
                InputStream inputStream = resource.getInputStream();
                courses = objectMapper.readValue(inputStream,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Course.class));
                System.out.println("Successfully loaded " + courses.size() + " courses");
            } else {
                System.out.println("courses.json file not found in resources directory");
                courses = List.of(); // Empty list if file not found
            }
        } catch (Exception e) {
            System.err.println("Error loading courses from JSON: " + e.getMessage());
            courses = List.of(); // Empty list on error
        }
    }

    @GetMapping("/subscribe/{calenderId}")
    public ResponseEntity<byte[]> generateCalendar(@PathVariable String calenderId) {

        List<CalenderCourse> calenderCourseList = calenderService.getCalenderCourseList(calenderId);
        if(calenderCourseList == null || calenderCourseList.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {

            Calendar calendar = new Calendar();
            calendar.add(new ProdId("-//Ben Fortuna//iCal4j 1.0//EN"));
            calendar.add(ImmutableVersion.VERSION_2_0);
            calendar.add(ImmutableCalScale.GREGORIAN);
            List<VEvent> vEvents = new ArrayList<>();


            for (CalenderCourse calenderCourse : calenderCourseList) {
                Course course = ustCourseService.getCourseDetail(calenderCourse.getCourseId(), calenderCourse.getSubject(), calenderCourse.getSectionName());
                vEvents.addAll(getEventFromCourse(course, calenderId));
            }
            for (VEvent vEvent : vEvents) {
                calendar.add(vEvent);
            }

            // Generate ICS content
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            CalendarOutputter outputter = new CalendarOutputter();
            calendar.add(new Name("UST Course Calendar"));
            outputter.output(calendar, outputStream);

            // Prepare response
            byte[] icsContent = outputStream.toByteArray();
            String filename = generateFilename("UST Course Calender");

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE)
                    .body(icsContent);

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate calendar file", e);
        }
    }
    private String generateFilename(String title) {
        // Clean title for filename
        String cleanTitle = title.replaceAll("[^a-zA-Z0-9\\s]", "").replaceAll("\\s+", "_");
        return cleanTitle + ".ics";
    }


    private String convert(String str) {
        StringBuilder builder = new StringBuilder(str);
        builder.setCharAt(4, Character.toLowerCase(str.charAt(4)));
        builder.setCharAt(5, Character.toLowerCase(str.charAt(5)));
        return builder.toString();

    }
    private List<VEvent> getEventFromCourse(Course course, String calenderId) {
        if(course == null) {
            return Collections.emptyList();
        }
        List<VEvent> events = new ArrayList<>();
        Optional<Section> section = course.getSections().stream().findAny();
        if(section.isPresent()) {
            List<CourseSchedule> schedules = section.get().getCourseSchedule();
            for(CourseSchedule schedule : schedules) {
                if(!schedule.isValid()) {
                    continue;
                }
                LocalDate startDate = LocalDate.parse(convert(schedule.getStartDate()), formatter);
                LocalDate endDate = LocalDate.parse(convert(schedule.getEndDate()), formatter);
                LocalTime startTime = LocalTime.parse(schedule.getStartTime(), timeFormatter);
                LocalTime endTime = LocalTime.parse(schedule.getEndTime().toUpperCase(), timeFormatter);
                LocalDateTime startDateTime = LocalDateTime.of(startDate, startTime);
                LocalDateTime endDateTime = startDate.atTime(endTime.getHour(), endTime.getMinute());

                Recur<LocalDate> recur = new Recur<>(Frequency.WEEKLY, endDate);

                for (DayOfWeek weekDay: schedule.getWeekDays()) {
                    switch (weekDay) {
                        case MONDAY:
                            recur.getDayList().add(WeekDay.MO);
                            break;
                        case TUESDAY:
                             recur.getDayList().add(WeekDay.TU);
                             break;

                        case WEDNESDAY:
                            recur.getDayList().add(WeekDay.WE);
                            break;
                        case THURSDAY:
                            recur.getDayList().add(WeekDay.TH);
                            break;
                        case FRIDAY:
                            recur.getDayList().add(WeekDay.FR);
                            break;
                        case SATURDAY:
                            recur.getDayList().add(WeekDay.SA);
                            break;
                        case SUNDAY:
                            recur.getDayList().add(WeekDay.SU);
                            break;
                    }
                }
                VEvent event = new VEvent(startDateTime, endDateTime, course.getCourseName() +  section.get().getSectionName());
                event.add(uidGenerator.generateUid());
                event.add(new Location(schedule.getLocation()));
                event.add(new Description(schedule.getDescription() + "\nSource: https:\\\\ust-calender.itluobo.com\nCalender ID: " + calenderId));
                event.add(new LocationType(net.fortuna.ical4j.model.LocationType.school));
                event.add(new Geo(new BigDecimal("22.333829382770073"), new BigDecimal("114.26496604089081")));

                events.add(event);
            }
        }
        return events;
    }

    @PostMapping("/create")
    public CalenderCreateResp createCalender(@RequestBody Set<CalenderCreateReq> calenderCreateReqList) {
        Calender calender = new Calender();
        calender.setCalenderId(UUID.randomUUID().toString());
        calender = calenderService.createCalender(calender);
        for (CalenderCreateReq req: calenderCreateReqList) {
            calenderService.addSchedule(calender.getId(), req.getCourseId(), req.getSubject(), req.getSectionName());
        }
        CalenderCreateResp resp = new CalenderCreateResp();
        resp.setCalenderId(calender.getCalenderId());
        return resp;
    }

}
