package uk.ac.royalholloway.arcampustour

object BuildingRepository {

    // Define the specific Building Objects
    private val foundersInfo = BuildingInfo(
        "Founder's Building",
        "The main, iconic building of Royal Holloway. It was opened by Queen Victoria in 1886.",
        "https://www.royalholloway.ac.uk/student-life/our-campus/explore-the-campus/places-of-interest/founder-s-building/",
        R.drawable.rhul
    )

    private val libraryInfo = BuildingInfo(
        "Emily Wilding Davison Building",
        "This is the main library and student services building, opened in 2017.",
        "https://www.royalholloway.ac.uk/student-life/our-campus/explore-the-campus/places-of-interest/the-emily-wilding-davison-building/",
        R.drawable.rhul
    )

    private val suInfo = BuildingInfo(
        "Student's Union (SU)",
        "Home to events, student support, and various food and drink outlets.",
        "https://www.su.rhul.ac.uk/",
        R.drawable.rhul
    )

    private val windsorInfo = BuildingInfo(
        "Windsor Auditorium",
        "A modern 400-seat auditorium used for lectures, conferences, and events. It was opened in 2005.",
        "https://www.royalholloway.ac.uk/about-us/our-campus/windsor-building/",
        R.drawable.rhul
    )
    private val sportsCentreInfo = BuildingInfo(
        "Sports Centre",
        "The hub for student sports, fitness, and active lifestyle on campus, featuring a gym, sports halls, and outdoor pitches.",
        "https://www.royalholloway.ac.uk/student-life/sports-and-active-lifestyle/",
        R.drawable.rhul
    )
    private val accomInfo = BuildingInfo(
        "Student Accommodation",
        "On-campus student halls providing a comfortable and convenient living environment close to all university facilities.",
        "https://www.royalholloway.ac.uk/studying-here/accommodation/",
        R.drawable.rhul
    )

    private val backgateInfo = BuildingInfo(
        "Campus Back Gate",
        "The rear pedestrian and vehicle entrance to the Royal Holloway campus.",
        "https://www.royalholloway.ac.uk/about-us/our-campus/",
        R.drawable.rhul
    )

    private val bedfordInfo = BuildingInfo(
        "Bedford Building",
        "Home to the Computer Science and Mathematics departments, featuring modern computing labs and lecture spaces.",
        "https://www.royalholloway.ac.uk/research-and-teaching/departments-and-schools/computer-science/",
        R.drawable.rhul
    )

    private val bourneInfo = BuildingInfo(
        "Bourne Laboratory",
        "The Bourne Laboratory houses the Department of Biological Sciences and features extensive scientific research facilities.",
        "https://www.royalholloway.ac.uk/research-and-teaching/departments-and-schools/biological-sciences/",
        R.drawable.rhul
    )

    private val derbyshireInfo = BuildingInfo(
        "Derbyshire Building",
        "Provides essential academic teaching spaces and administrative offices for the university.",
        "https://www.royalholloway.ac.uk/about-us/our-campus/",
        R.drawable.rhul
    )

    private val hubFoodInfo = BuildingInfo(
        "The Hub",
        "A vibrant central dining area and gathering space offering a variety of food options for students and staff.",
        "https://www.royalholloway.ac.uk/student-life/food-and-drink/",
        R.drawable.rhul
    )

    private val mccreaInfo = BuildingInfo(
        "McCrea Building",
        "Named after the famous mathematician William McCrea, this building hosts key departmental facilities and seminar rooms.",
        "https://www.accessable.co.uk/royal-holloway-university-of-london/access-guides/mccrea-building#DFB9002A-B1E3-D94F-9A0C-984C8B5D5D01",
        R.drawable.rhul
    )

    private val williamsonInfo = BuildingInfo(
        "Williamson Building",
        "The Williamson Building provides specialized teaching and research facilities, primarily for the Earth Sciences department.",
        "https://www.royalholloway.ac.uk/research-and-teaching/departments-and-schools/earth-sciences/",
        R.drawable.rhul
    )

    private val wolfsonInfo = BuildingInfo(
        "Wolfson Laboratory",
        "The Wolfson Laboratory provides state-of-the-art research facilities and teaching spaces for science students.",
        "https://www.royalholloway.ac.uk/about-us/our-campus/",
        R.drawable.rhul
    )

    private val sportsCentreInfo1 = BuildingInfo(
        "Sports Centre",
        "The hub for student sports, fitness, and active lifestyle on campus, featuring a gym, sports halls, and outdoor pitches.",
        "https://www.royalholloway.ac.uk/student-life/sports-and-active-lifestyle/",
        R.drawable.rhul
    )
    private val hortonInfo = BuildingInfo(
        "Horton Building",
        "Provides excellent teaching and office spaces, primarily serving the Social Sciences departments.",
        "https://www.royalholloway.ac.uk/about-us/our-campus/",
        R.drawable.rhul
    )

    private val shillingInfo = BuildingInfo(
        "Shilling Building",
        "A state-of-the-art facility featuring creative workspaces, modern lecture theatres, and collaborative study zones.",
        "https://www.royalholloway.ac.uk/about-us/our-campus/",
        R.drawable.rhul
    )

    private val boilerhouseInfo = BuildingInfo(
        "Boilerhouse Café",
        "A unique, atmospheric cafe and social space set within the university's historic former boiler house courtyard.",
        "https://www.royalholloway.ac.uk/student-life/food-and-drink/boilerhouse-cafe/",
        R.drawable.rhul
    )

    private val mooreInfo = BuildingInfo(
        "Moore Building",
        "Home to the School of Business and Management, featuring modern lecture theatres and seminar rooms.",
        "https://www.royalholloway.ac.uk/research-and-teaching/departments-and-schools/business-and-management/",
        R.drawable.rhul
    )

    private val tukeInfo = BuildingInfo(
        "Tuke Building",
        "Offers diverse teaching rooms and administrative support, situated within the beautiful central campus grounds.",
        "https://www.royalholloway.ac.uk/about-us/our-campus/",
        R.drawable.rhul
    )


    // Create the Map that links AR marker names to the objects
    private val buildingInfoMap = mapOf(
        "founders_main" to foundersInfo,
        "founders_main2" to foundersInfo,
        "founders_front" to foundersInfo,
        "founders_front2" to foundersInfo,
        "founders_side" to foundersInfo,
        "founders_side2" to foundersInfo,
        "library" to libraryInfo,
        "library1" to libraryInfo,
        "library2" to libraryInfo,
        "student_union" to suInfo,
        "windsor_auditorium" to windsorInfo,
        "sports_hall" to sportsCentreInfo1,
        "student_union" to suInfo,
        "SU" to suInfo,
        "SU1" to suInfo,
        "SuShop" to suInfo,
        "accom" to accomInfo,
        "backgate" to backgateInfo,
        "backgate1" to backgateInfo,
        "bedford" to bedfordInfo,
        "Bedford" to bedfordInfo,
        "bourne" to bourneInfo,
        "Bourne1" to bourneInfo,
        "derbyshire" to derbyshireInfo,
        "hubFood" to hubFoodInfo,
        "Hub1" to hubFoodInfo,
        "Mcrea" to mccreaInfo,
        "sports" to sportsCentreInfo,
        "Williamson" to williamsonInfo,
        "wolfsen" to wolfsonInfo,
        "horton1" to hortonInfo,
        "horton3" to hortonInfo,
        "beford2" to bedfordInfo,
        "mcrea3" to mccreaInfo,
        "mcrea4" to mccreaInfo,
        "mcrea5" to mccreaInfo,
        "business" to mooreInfo,
        "More" to mooreInfo,
        "windsor2" to windsorInfo,
        "Shilling" to shillingInfo,
        "boilerRestaurant1" to boilerhouseInfo,
        "Tuke2" to tukeInfo
    )


    /**
     * Helper function to retrieve building data safely.
     * Returns null if the marker name isn't recognized.
     */
    fun getBuildingData(markerName: String?): BuildingInfo? {
        return buildingInfoMap[markerName]
    }
}