const fs = require('fs');
const readline = require('readline');

async function processTranscript() {
    const transcriptPath = 'C:\\Users\\rushank\\.gemini\\antigravity-ide\\brain\\3d02c934-4e81-4379-ad65-652bdf1032fe\\.system_generated\\logs\\transcript.jsonl';
    if (!fs.existsSync(transcriptPath)) {
        console.log("Transcript not found at " + transcriptPath);
        return;
    }

    const fileStream = fs.createReadStream(transcriptPath);
    const rl = readline.createInterface({
        input: fileStream,
        crlfDelay: Infinity
    });

    const edits = []; 

    for await (const line of rl) {
        try {
            const entry = JSON.parse(line);
            if (entry.tool_calls) {
                for (const call of entry.tool_calls) {
                    if (call.function.name === 'default_api:multi_replace_file_content') {
                        const args = JSON.parse(call.function.arguments);
                        const file = args.TargetFile;
                        if (args.ReplacementChunks) {
                            for (const chunk of args.ReplacementChunks) {
                                edits.push({
                                    file: file,
                                    target: chunk.TargetContent,
                                    replacement: chunk.ReplacementContent,
                                    type: 'replace'
                                });
                            }
                        }
                    } else if (call.function.name === 'default_api:replace_file_content') {
                        const args = JSON.parse(call.function.arguments);
                        const file = args.TargetFile;
                        edits.push({
                            file: file,
                            target: args.TargetContent,
                            replacement: args.ReplacementContent,
                            type: 'replace'
                        });
                    } else if (call.function.name === 'default_api:write_to_file') {
                        const args = JSON.parse(call.function.arguments);
                        const file = args.TargetFile;
                        // Ignore artifacts
                        if (!file.includes('brain\\3d02c934')) {
                            edits.push({
                                file: file,
                                type: 'create'
                            });
                        }
                    }
                }
            }
        } catch (e) {
            // ignore JSON parse error
        }
    }

    console.log(`Found ${edits.length} edits.`);

    // Group edits by file
    const editsByFile = {};
    for (const edit of edits) {
        if (!editsByFile[edit.file]) {
            editsByFile[edit.file] = [];
        }
        editsByFile[edit.file].push(edit);
    }

    // Apply in reverse
    for (const file in editsByFile) {
        const fileEdits = editsByFile[file].reverse();
        
        // Handle creations
        const createEdit = fileEdits.find(e => e.type === 'create');
        if (createEdit) {
            if (fs.existsSync(file)) {
                console.log(`Deleting created file ${file}`);
                fs.unlinkSync(file);
            }
            continue; // Skip replacements for a file we just deleted
        }

        if (fs.existsSync(file)) {
            let content = fs.readFileSync(file, 'utf8');
            let appliedCount = 0;
            for (const edit of fileEdits) {
                if (edit.type === 'replace') {
                    if (content.includes(edit.replacement)) {
                        content = content.replace(edit.replacement, edit.target);
                        appliedCount++;
                    } else {
                        // try normalizing line endings
                        const normContent = content.replace(/\r\n/g, '\n');
                        const normRep = edit.replacement.replace(/\r\n/g, '\n');
                        const normTar = edit.target.replace(/\r\n/g, '\n');
                        if (normContent.includes(normRep)) {
                            content = normContent.replace(normRep, normTar);
                            // restore to original OS line endings maybe?
                            // For safety, just write it normalized
                            appliedCount++;
                        } else {
                            console.log(`Warning: Could not find replacement block to revert in ${file}`);
                        }
                    }
                }
            }
            if (appliedCount > 0) {
                fs.writeFileSync(file, content, 'utf8');
                console.log(`Reverted ${appliedCount} edits in ${file}`);
            }
        } else {
            console.log(`File not found: ${file}`);
        }
    }
}

processTranscript();
