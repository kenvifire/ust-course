package com.itluobo.ustcourse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itluobo.ustcourse.domain.*;
import com.itluobo.ustcourse.service.CalenderService;
import com.itluobo.ustcourse.service.UstCourseService;
import com.itluobo.ustcourse.vo.CalenderCourseQueryVO;
import com.itluobo.ustcourse.vo.CalenderCreateRequest;
import com.itluobo.ustcourse.vo.CalenderCreateResp;
import com.itluobo.ustcourse.vo.CalenderViewResp;
import com.itluobo.ustcourse.vo.CalenderNameUpdateRequest;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.data.CalendarParser;
import net.fortuna.ical4j.data.CalendarParserFactory;
import net.fortuna.ical4j.extensions.model.property.WrCalName;
import net.fortuna.ical4j.extensions.model.property.WrTimezone;
import net.fortuna.ical4j.model.*;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.*;
import net.fortuna.ical4j.model.property.LocationType;
import net.fortuna.ical4j.model.property.immutable.ImmutableCalScale;
import net.fortuna.ical4j.model.property.immutable.ImmutableVersion;
import net.fortuna.ical4j.transform.recurrence.Frequency;
import net.fortuna.ical4j.util.RandomUidGenerator;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
@RequestMapping({"/api/calender/", "/api/calendar/"})
@CrossOrigin(origins = {"http://localhost:3000", "https://ust-calender.itluobo.com"})
public class CalenderController {
    private static final Logger logger = LoggerFactory.getLogger(CalenderController.class);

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
                logger.info("Successfully loaded {} courses", courses.size());
            } else {
                logger.info("courses.json file not found in resources directory");
                courses = List.of(); // Empty list if file not found
            }
        } catch (Exception e) {
            System.err.println("Error loading courses from JSON: " + e.getMessage());
            courses = List.of(); // Empty list on error
        }
    }

    @GetMapping("/subscribe/{calenderId}")
    public ResponseEntity<byte[]> generateCalendar(@PathVariable String calenderId) {
        logger.info("Generating calendar for {}", calenderId);
        Calender cal = calenderService.getCalenderById(calenderId);
        if(cal == null) {
            logger.info("Calender not found");
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        List<CalenderCourse> calenderCourseList = calenderService.getCalenderCourseList(calenderId);
        if(calenderCourseList == null || calenderCourseList.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {

            Calendar calendar = new Calendar();
            calendar.add(new ProdId("-//Ben Fortuna//iCal4j 1.0//EN"));
            calendar.add(ImmutableVersion.VERSION_2_0);
            calendar.add(ImmutableCalScale.GREGORIAN);
            WrCalName wrCalName = new WrCalName();
            wrCalName.setValue(StringUtils.isEmpty(cal.getCalenderName()) ? calenderId : cal.getCalenderName());
            calendar.add(wrCalName);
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
            outputter.output(calendar, outputStream);

            // Prepare response
            byte[] icsContent = outputStream.toByteArray();
            String filename = generateFilename(calenderId);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE)
                    .body(icsContent);

        } catch (Exception e) {
            logger.error(e.getMessage());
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
                event.add(new Description(schedule.getDescription() + "\nSource: https://ust-calender.itluobo.com/calendar/view/" + calenderId + "\nCalendar ID: " + calenderId));
                event.add(new LocationType(net.fortuna.ical4j.model.LocationType.school));
                event.add(new Geo(new BigDecimal("22.333829382770073"), new BigDecimal("114.26496604089081")));

                events.add(event);
            }
        }
        return events;
    }

    @PostMapping("/create")
    public CalenderCreateResp createCalender(@RequestBody CalenderCreateRequest request) {
        logger.info("createCalender request: {}", request);
        Calender calender = new Calender();
        calender.setCalenderId(UUID.randomUUID().toString());
        if (request.getCalenderName() != null && !request.getCalenderName().trim().isEmpty()) {
            calender.setCalenderName(request.getCalenderName().trim());
        }
        calender = calenderService.createCalender(calender);
        for (CalenderCourseQueryVO req: request.getCourses()) {
            calenderService.addSchedule(calender.getId(), req.getCourseId(), req.getSubject(), req.getSectionName());
        }
        CalenderCreateResp resp = new CalenderCreateResp();
        resp.setCalenderId(calender.getCalenderId());
        logger.info("createCalender resp  {}", calender.getCalenderId());
        return resp;
    }

    @GetMapping("/view/{calenderId}")
    public ResponseEntity<CalenderViewResp> getCalenderView(@PathVariable("calenderId") String calenderId) {
        logger.info("getCalenderView: {}", calenderId);
        Calender calender = calenderService.getCalenderById(calenderId);
        if(calender == null) {
            logger.info("getCalenderView: {}, null result", calenderId);
            return ResponseEntity.notFound().build();
        }

        List<CalenderCourse> calenderCourseList = calenderService.getCalenderCourseList(calenderId);
        if(calenderCourseList == null) {
            return ResponseEntity.notFound().build();
        }

        List<CalenderCourseQueryVO> calenderViewRespList = new ArrayList<>();
        for (CalenderCourse calenderCourse : calenderCourseList) {
            CalenderCourseQueryVO queryVO = new CalenderCourseQueryVO();
            queryVO.setCourseId(calenderCourse.getCourseId());
            queryVO.setSubject(calenderCourse.getSubject());
            queryVO.setSectionName(calenderCourse.getSectionName());
            calenderViewRespList.add(queryVO);
        }

        CalenderViewResp calenderViewResp = new CalenderViewResp();
        calenderViewResp.setCalenderId(calender.getCalenderId());
        calenderViewResp.setCalenderName(calender.getCalenderName());
        calenderViewResp.setCourses(calenderViewRespList);

        logger.info("getCalenderView: {} success", calenderId);

        return ResponseEntity.ok(calenderViewResp);
    }

    @PostMapping("/edit/{calenderId}")
    public ResponseEntity<CalenderCreateResp> updateCalender(@PathVariable("calenderId") String calenderId,
                                             @RequestBody Set<CalenderCourseQueryVO> calenderCourseQueryVOList) {
        logger.info("Calender update request");
        Calender calender = calenderService.getCalenderById(calenderId);
        if(calender == null) {
            return ResponseEntity.notFound().build();
        }
        calenderService.removeSchedule(calender.getId());
        for (CalenderCourseQueryVO req: calenderCourseQueryVOList) {
            calenderService.addSchedule(calender.getId(), req.getCourseId(), req.getSubject(), req.getSectionName());
        }
        logger.info("Calender update response success");
        return ResponseEntity.ok(new CalenderCreateResp());
    }

    @PostMapping("/updateName/{calenderId}")
    public ResponseEntity<Void> updateCalenderName(@PathVariable("calenderId") String calenderId,
                                                    @RequestBody CalenderNameUpdateRequest request) {
        logger.info("Calender Name Update");
        Calender calender = calenderService.getCalenderById(calenderId);
        if(calender == null) {
            return ResponseEntity.notFound().build();
        }
        calenderService.updateCalenderName(calenderId, request.getCalenderName());
        logger.info("Calender Name Update Success");
        return ResponseEntity.ok().build();
    }

}
