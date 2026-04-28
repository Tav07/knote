<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Knote - Note Taking App</title>
    <link rel="stylesheet" href="https://unpkg.com/tachyons@4.12.0/css/tachyons.min.css">
    <style>
        body { background-color: #f6f6f6; }
        .note-container { background-color: white; border-radius: 8px; }
        .note-content img { max-width: 100%; height: auto; }
    </style>
</head>
<body class="pa4">
    <div class="mw8 center">
        <h1 class="f1 dark-blue tc">Knote</h1>
        <p class="tc gray">A note-taking application running on Kubernetes</p>
        
        <div class="pa4 bg-white br3 shadow-1">
            <h2 class="f3 dark-blue">Create a Note</h2>
            <form action="/note" method="post" enctype="multipart/form-data" class="mb4">
                <div class="mb3">
                    <textarea name="description" rows="4" class="w-100 pa2 ba b--black-20 br2" placeholder="Write your note in Markdown...">${description!""}</textarea>
                </div>
                <div class="flex items-center gap2 mb3">
                    <input type="file" name="image" accept="image/*" class="pa2">
                    <button type="submit" name="upload" value="Upload" class="pa2 bg-blue white br2 pointer">Upload Image</button>
                </div>
                <div class="flex gap2">
                    <button type="submit" name="publish" value="Publish" class="pa3 bg-dark-blue white br2 pointer b--none">Publish Note</button>
                </div>
            </form>
            
            <#if error??>
            <div class="pa3 bg-red white br2 mb3">${error}</div>
            </#if>
        </div>
        
        <h2 class="f3 dark-blue mt4">Notes</h2>
        <#if notes?? && notes?size gt 0>
            <#list notes as note>
            <div class="pa4 mb3 bg-white br3 shadow-1 note-container">
                <div class="note-content">${note.description}</div>
                <div class="mt2 gray f6">ID: ${note.id}</div>
            </div>
            </#list>
        <#else>
            <p class="gray tc">No notes yet. Create your first note above!</p>
        </#if>
    </div>
</body>
</html>