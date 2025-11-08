$(document).ready(function() {
    $('.message').hover(
        function() {
            var link = $("<a>")
                .attr("href", "#")
                .addClass("reply")
                .text("Reply to this post");
            $(this).append(link);
        },
        function() {
            $(this).find("a.reply")
                .remove();
        }
    )
    
});