package com.leadgen.hunter.data.util

import com.leadgen.hunter.domain.model.Lead

object PitchGenerator {
    fun generatePitch(lead: Lead): String {
        val subject = when {
            lead.needsWebsite -> "Strategic Digital Expansion Proposal for ${lead.name}"
            lead.technologies.isNotEmpty() -> "Optimizing ${lead.name}'s ${lead.technologies.first()} Infrastructure"
            else -> "Digital Transformation Strategy for ${lead.name}"
        }

        val body = StringBuilder()
        body.append("Dear Admissions and Management Team at ${lead.name},\n\n")
        
        if (lead.needsWebsite) {
            body.append("I recently analyzed ${lead.name}'s digital presence and noted that you currently do not have a dedicated official web portal. In an increasingly competitive landscape, a premium website is the most critical asset for parent engagement and student conversion.\n\n")
            body.append("We specialize in deploying high-conversion digital portals for institutions like yours. Our proposed solution for ${lead.name} includes full SEO optimization and local search dominance.\n")
        } else {
            body.append("I've been auditing ${lead.name}'s current digital infrastructure")
            if (lead.technologies.isNotEmpty()) {
                body.append(", specifically your implementation of ${lead.technologies.joinToString()}. ")
            } else {
                body.append(". ")
            }
            body.append("While your current foundation is solid, our analysis indicates several key opportunities to enhance the user experience and automate lead capture flows.\n\n")
            body.append("A modern UI refresh could significantly elevate ${lead.name}'s brand perception among prospective high-value applicants.\n")
        }

        if (lead.socialLinks.isEmpty()) {
            body.append("\nFurthermore, we identified a limited social media footprint. Establishing a verified presence on LinkedIn and Instagram is essential for institutional credibility in 2024.\n")
        }

        if ((lead.rating ?: 5.0) < 4.0) {
            body.append("\nWe also noticed some feedback on public platforms that suggests a reputation management strategy would be highly beneficial to ensure your excellence is accurately reflected online.\n")
        }

        body.append("\nWould you be open to a 10-minute executive briefing this week to review a custom digital roadmap for ${lead.name}?\n\n")
        body.append("Best regards,\n[Your Name]\nLeadGen Hunter Associate | Elite Solutions")

        return "Subject: $subject\n\n$body"
    }
}